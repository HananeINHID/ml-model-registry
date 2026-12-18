
package ma.inpt.mlregistry.dto;

import java.time.Instant;
import java.util.List;

public record ModelPreviewDTO(
    String id,
    String name,
    String description,
    String framework,
    String version,
    int downloads,
    List<String> tags,
    Instant publishDate,
    UserPreviewDTO owner
) {}
