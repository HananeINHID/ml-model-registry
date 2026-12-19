package ma.inpt.mlregistry.controller;

import java.util.Map;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import ma.inpt.mlregistry.dto.EvaluationCreateDto;
import ma.inpt.mlregistry.dto.EvaluationDto;
import ma.inpt.mlregistry.dto.PageResponse;
import ma.inpt.mlregistry.service.EvaluationService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @GetMapping("/evaluations")
    public PageResponse<EvaluationDto> getEvaluations(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) int limit) {
        return evaluationService.getEvaluations(page, Math.min(limit, 100));
    }

    @GetMapping("/models/{id}/evaluations")
    public PageResponse<EvaluationDto> getByModel(@PathVariable String id,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) int limit) {
        return evaluationService.getByModel(id, page, Math.min(limit, 100));
    }

    @GetMapping("/users/{id}/evaluations")
    public PageResponse<EvaluationDto> getByUser(@PathVariable String id,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) int limit) {
        return evaluationService.getByUser(id, page, Math.min(limit, 100));
    }

    @PostMapping("/evaluations")
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluationDto create(@Valid @RequestBody EvaluationCreateDto dto) {
        return evaluationService.create(dto);
    }

    @DeleteMapping("/evaluations/{id}")
    public Map<String, String> delete(@PathVariable String id) {
        return Map.of("id", evaluationService.delete(id));
    }
}
