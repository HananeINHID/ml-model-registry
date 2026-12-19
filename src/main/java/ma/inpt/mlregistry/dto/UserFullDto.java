package ma.inpt.mlregistry.dto;

import java.time.Instant;

public record UserFullDto(
    String id,
    String title,
    String firstName,
    String lastName,
    String email,
    String picture,
    LocationDto location,
    Instant registerDate
) {}
