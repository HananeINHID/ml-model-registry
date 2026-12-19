package ma.inpt.mlregistry.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ma.inpt.mlregistry.entity.Location;

public record LocationDto(
    @NotBlank @Size(min = 5, max = 100) String street,
    @NotBlank @Size(min = 2, max = 30) String city,
    @NotBlank @Size(min = 2, max = 30) String state,
    @NotBlank @Size(min = 2, max = 30) String country,
    @NotBlank @Pattern(regexp = Location.TIMEZONE_PATTERN) String timezone
) {}
