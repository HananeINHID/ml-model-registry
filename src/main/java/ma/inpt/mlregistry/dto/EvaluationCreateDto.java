package ma.inpt.mlregistry.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ma.inpt.mlregistry.entity.Evaluation;

public record EvaluationCreateDto(
    @NotBlank String author,
    @NotBlank String model,
    @NotNull @Pattern(regexp = Evaluation.METRIC_PATTERN) String metric,
    @NotNull Double value,
    @Size(min = 2, max = 100) String datasetName,
    @Size(min = 2, max = 500) String comment
) {
    @JsonIgnore
    @AssertTrue(message = "Value is outside the allowed range for the metric")
    public boolean isValueValid() { return Evaluation.isValidValue(metric, value); }
}
