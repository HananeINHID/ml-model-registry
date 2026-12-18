
package ma.inpt.mlregistry.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record ModelCreateDTO(

    @NotBlank
    @Size(min = 3, max = 50)
    String name,

    @NotBlank
    @Size(min = 6, max = 1000)
    String description,

    @NotBlank
    @Pattern(regexp = "pytorch|tensorflow|sklearn|xgboost|other")
    String framework,

    @NotBlank
    String version,

    @NotBlank
    @Size(min = 6, max = 200)
    @Pattern(regexp = "^https?://[A-Za-z0-9.-]+(?::[0-9]{1,5})?(?:[/#?][^\\s]*)?$")
    String artifactUrl,

    List<String> tags,

    @NotBlank
    String owner

) {}
