package ma.inpt.mlregistry.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserCreateDto(
    String title,
    @NotBlank String firstName,
    @NotBlank String lastName,
    @NotBlank @Email String email,
    String picture,
    @NotNull @Valid LocationDto location
) {}
