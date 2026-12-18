package ma.inpt.mlregistry.dto;

public record UserFullDto(
    String id,
    String title,
    String firstName,
    String lastName,
    String email,
    String picture,
    LocationDto location
) {}
