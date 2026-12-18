
package ma.inpt.mlregistry.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record ModelUpdateDTO(

    @Size(min = 3, max = 50)
    @Pattern(regexp = ".*\\S.*")
    String name,

    @Size(min = 6, max = 1000)
    @Pattern(regexp = ".*\\S.*")
    String description,

    @Pattern(regexp = "pytorch|tensorflow|sklearn|xgboost|other")
    String framework,

    @Pattern(regexp = ".*\\S.*")
    String version,

    @Size(min = 6, max = 200)
    @Pattern(regexp = "^https?://[A-Za-z0-9.-]+(?::[0-9]{1,5})?(?:[/#?][^\\s]*)?$")
    String artifactUrl,

    List<String> tags

) {}
