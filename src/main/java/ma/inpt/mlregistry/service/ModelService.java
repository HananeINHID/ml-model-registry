
package ma.inpt.mlregistry.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Join;

import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.entity.*;
import ma.inpt.mlregistry.exception.ResourceNotFoundException;
import ma.inpt.mlregistry.exception.ResourceConflictException;
import ma.inpt.mlregistry.repository.*;

@Service
public class ModelService {

    private final ModelRepository modelRepository;
    private final UserRepository userRepository;
    private final TagService tagService;
    private final EvaluationRepository evaluationRepository;

    public ModelService(
            ModelRepository modelRepository,
            UserRepository userRepository,
            TagService tagService,
            EvaluationRepository evaluationRepository) {

        this.modelRepository = modelRepository;
        this.userRepository = userRepository;
        this.tagService = tagService;
        this.evaluationRepository = evaluationRepository;
    }

    // Conversion User vers UserPreviewDTO
    private UserPreviewDTO toUserPreview(User user) {
        return new UserPreviewDTO(
            user.getId(),
            user.getTitle(),
            user.getFirstName(),
            user.getLastName(),
            user.getPicture()
        );
    }

    // Conversion Model vers ModelPreviewDTO
    private ModelPreviewDTO toPreview(MlModel model) {

        String description = model.getDescription();

        if (description.length() > 50) {
            description = description.substring(0, 47) + "...";
        }

        return new ModelPreviewDTO(
            model.getId(),
            model.getName(),
            description,
            model.getFramework(),
            model.getVersion(),
            model.getDownloads(),
            model.getTags().stream()
                .map(Tag::getName)
                .sorted()
                .toList(),
            model.getPublishDate(),
            toUserPreview(model.getOwner())
        );
    }

    // Conversion Model vers ModelDTO complet
    private ModelDTO toDTO(MlModel model) {

        return new ModelDTO(
            model.getId(),
            model.getName(),
            model.getDescription(),
            model.getFramework(),
            model.getVersion(),
            model.getArtifactUrl(),
            model.getDownloads(),
            model.getTags().stream()
                .map(Tag::getName)
                .sorted()
                .toList(),
            model.getPublishDate(),
            toUserPreview(model.getOwner())
        );
    }

    private MlModel findModel(String id) {
        return modelRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Model not found: " + id)
            );
    }

    // Création d'un modèle
    @Transactional
    public ModelDTO createModel(ModelCreateDTO dto) {

        User owner = userRepository.findById(dto.owner())
            .orElseThrow(() ->
                new ResourceNotFoundException("Owner not found")
            );

        MlModel model = new MlModel();

        model.setName(dto.name());
        model.setDescription(dto.description());
        model.setFramework(dto.framework());
        model.setVersion(dto.version());
        model.setArtifactUrl(dto.artifactUrl());
        model.setDownloads(0);
        model.setOwner(owner);

        if (dto.tags() != null) {
            Set<Tag> tags = dto.tags().stream()
                .filter(tag -> tag != null && !tag.isBlank())
                .map(tagService::getOrCreateTag)
                .collect(Collectors.toSet());

            model.setTags(tags);
        }

        return toDTO(modelRepository.save(model));
    }

    // Consultation par ID
    @Transactional(readOnly = true)
    public ModelDTO getModel(String id) {
        return toDTO(findModel(id));
    }

    // Liste des modèles avec filtres et pagination
    @Transactional(readOnly = true)
    public PageResponse<ModelPreviewDTO> getModels(
            int page,
            int limit,
            String ownerId,
            String tagName) {

        Pageable pageable = PageRequest.of(
            page - 1,
            limit,
            Sort.by(Sort.Direction.DESC, "publishDate")
        );

        Specification<MlModel> specification = (root, query, cb) -> {
            query.distinct(true);
            return cb.conjunction();
        };

        if (ownerId != null && !ownerId.isBlank()) {
            specification = specification.and(
                (root, query, cb) ->
                    cb.equal(root.get("owner").get("id"), ownerId)
            );
        }

        if (tagName != null && !tagName.isBlank()) {
            specification = specification.and(
                (root, query, cb) -> {
                    Join<MlModel, Tag> tags = root.join("tags");
                    return cb.equal(
                        cb.lower(tags.get("name")),
                        tagName.trim().toLowerCase()
                    );
                }
            );
        }

        Page<MlModel> result =
            modelRepository.findAll(specification, pageable);

        List<ModelPreviewDTO> data = result.getContent()
            .stream()
            .map(this::toPreview)
            .toList();

        return new PageResponse<>(
            data,
            result.getTotalElements(),
            page,
            limit
        );
    }

    // Liste des modèles d'un utilisateur
    @Transactional(readOnly = true)
    public PageResponse<ModelPreviewDTO> getModelsByUser(
            String userId,
            int page,
            int limit) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }

        return getModels(page, limit, userId, null);
    }

    // Modification partielle
    @Transactional
    public ModelDTO updateModel(String id, ModelUpdateDTO dto) {

        MlModel model = findModel(id);

        if (dto.name() != null) {
            model.setName(dto.name());
        }

        if (dto.description() != null) {
            model.setDescription(dto.description());
        }

        if (dto.framework() != null) {
            model.setFramework(dto.framework());
        }

        if (dto.version() != null) {
            model.setVersion(dto.version());
        }

        if (dto.artifactUrl() != null) {
            model.setArtifactUrl(dto.artifactUrl());
        }

        if (dto.tags() != null) {
            Set<Tag> tags = dto.tags().stream()
                .filter(tag -> tag != null && !tag.isBlank())
                .map(tagService::getOrCreateTag)
                .collect(Collectors.toSet());

            model.setTags(tags);
        }

        return toDTO(modelRepository.save(model));
    }

    // Suppression
    @Transactional
    public String deleteModel(String id) {

        MlModel model = findModel(id);

        // Une évaluation conserve sa référence au modèle publié.
        if (evaluationRepository.existsByModel_Id(id)) {
            throw new ResourceConflictException("MODEL_HAS_DEPENDENCIES", "Model has evaluations");
        }
        modelRepository.delete(model);

        return id;
    }
}
