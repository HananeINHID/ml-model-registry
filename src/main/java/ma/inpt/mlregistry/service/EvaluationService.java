package ma.inpt.mlregistry.service;

import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.entity.Evaluation;
import ma.inpt.mlregistry.entity.MlModel;
import ma.inpt.mlregistry.entity.User;
import ma.inpt.mlregistry.exception.ResourceNotFoundException;
import ma.inpt.mlregistry.repository.EvaluationRepository;
import ma.inpt.mlregistry.repository.ModelRepository;
import ma.inpt.mlregistry.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final UserRepository userRepository;
    private final ModelRepository modelRepository;

    public EvaluationService(EvaluationRepository evaluationRepository, UserRepository userRepository,
                             ModelRepository modelRepository) {
        this.evaluationRepository = evaluationRepository;
        this.userRepository = userRepository;
        this.modelRepository = modelRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<EvaluationDto> getEvaluations(int page, int limit) {
        return toPage(evaluationRepository.findAll(pageRequest(page, limit)), page, limit);
    }

    @Transactional(readOnly = true)
    public PageResponse<EvaluationDto> getByModel(String id, int page, int limit) {
        if (!modelRepository.existsById(id)) {
            throw new ResourceNotFoundException("Model not found: " + id);
        }
        return toPage(evaluationRepository.findByModel_Id(id, pageRequest(page, limit)), page, limit);
    }

    @Transactional(readOnly = true)
    public PageResponse<EvaluationDto> getByUser(String id, int page, int limit) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found: " + id);
        }
        return toPage(evaluationRepository.findByAuthor_Id(id, pageRequest(page, limit)), page, limit);
    }

    @Transactional
    public EvaluationDto create(EvaluationCreateDto dto) {
        User author = userRepository.findById(dto.author())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + dto.author()));
        MlModel model = modelRepository.findById(dto.model())
                .orElseThrow(() -> new ResourceNotFoundException("Model not found: " + dto.model()));
        Evaluation evaluation = new Evaluation();
        evaluation.setAuthor(author);
        evaluation.setModel(model);
        evaluation.setMetric(dto.metric());
        evaluation.setValue(dto.value());
        evaluation.setDatasetName(dto.datasetName());
        evaluation.setComment(dto.comment());
        return toDto(evaluationRepository.save(evaluation));
    }

    @Transactional
    public String delete(String id) {
        Evaluation evaluation = evaluationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evaluation not found: " + id));
        evaluationRepository.delete(evaluation);
        return id;
    }

    private PageRequest pageRequest(int page, int limit) {
        return PageRequest.of(page - 1, limit,
                Sort.by(Sort.Order.desc("publishDate"), Sort.Order.desc("id")));
    }

    private PageResponse<EvaluationDto> toPage(Page<Evaluation> result, int page, int limit) {
        return new PageResponse<>(result.getContent().stream().map(this::toDto).toList(),
                result.getTotalElements(), page, limit);
    }

    private EvaluationDto toDto(Evaluation evaluation) {
        User author = evaluation.getAuthor();
        UserPreviewDTO preview = new UserPreviewDTO(author.getId(), author.getTitle(),
                author.getFirstName(), author.getLastName(), author.getPicture());
        return new EvaluationDto(evaluation.getId(), evaluation.getMetric(), evaluation.getValue(),
                evaluation.getDatasetName(), evaluation.getComment(), preview,
                evaluation.getModel().getId(), evaluation.getPublishDate());
    }
}
