
package ma.inpt.mlregistry.controller;

import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.service.ModelService;
@Validated
@RestController
@RequestMapping
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    // GET /models
    @GetMapping("/models")
    public PageResponse<ModelPreviewDTO> getModels(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) int limit,
            @RequestParam(required = false) String owner_id,
            @RequestParam(required = false) String tag) {

        if (limit > 100) {
            limit = 100;
        }

        return modelService.getModels(
            page, limit, owner_id, tag
        );
    }

    // GET /models/{id}
    @GetMapping("/models/{id}")
    public ModelDTO getModel(@PathVariable String id) {
        return modelService.getModel(id);
    }

    // POST /models
    @PostMapping("/models")
    @ResponseStatus(HttpStatus.CREATED)
    public ModelDTO createModel(
            @Valid @RequestBody ModelCreateDTO dto) {

        return modelService.createModel(dto);
    }

    // PATCH /models/{id}
    @PatchMapping("/models/{id}")
    public ModelDTO updateModel(
            @PathVariable String id,
            @Valid @RequestBody ModelUpdateDTO dto) {

        return modelService.updateModel(id, dto);
    }

    // DELETE /models/{id}
    @DeleteMapping("/models/{id}")
    public java.util.Map<String, String> deleteModel(
            @PathVariable String id) {

        String deletedId = modelService.deleteModel(id);

        return java.util.Map.of("id", deletedId);
    }

    // GET /users/{id}/models
    @GetMapping("/users/{id}/models")
    public PageResponse<ModelPreviewDTO> getModelsByUser(
            @PathVariable String id,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) int limit) {

        if (limit > 100) {
            limit = 100;
        }

        return modelService.getModelsByUser(id, page, limit);
    }
}
