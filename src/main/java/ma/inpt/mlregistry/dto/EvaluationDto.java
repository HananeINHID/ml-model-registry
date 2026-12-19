package ma.inpt.mlregistry.dto;

import java.time.Instant;

public record EvaluationDto(
    String id,
    String metric,
    Double value,
    String datasetName,
    String comment,
    UserPreviewDTO author,
    String model,
    Instant publishDate
) {}
