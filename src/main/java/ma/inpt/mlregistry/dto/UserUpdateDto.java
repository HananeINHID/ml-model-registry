package ma.inpt.mlregistry.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;

public record UserUpdateDto(
    String title,
    @Pattern(regexp = "(?s).*\\S.*") String firstName,
    @Pattern(regexp = "(?s).*\\S.*") String lastName,
    String picture,
    @Valid LocationDto location
) {}
