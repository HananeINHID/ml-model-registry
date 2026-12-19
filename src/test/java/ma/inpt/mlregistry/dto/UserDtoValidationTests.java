package ma.inpt.mlregistry.dto;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import ma.inpt.mlregistry.entity.Location;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserDtoValidationTests {

    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();

    @AfterAll
    static void closeValidator() {
        FACTORY.close();
    }

    @Test
    void acceptsValidLocationsAndOptionalUpdates() {
        LocationDto location = new LocationDto("12 Rue Atlas", "Rabat", "Rabat", "Morocco", "+7:00");
        assertTrue(FACTORY.getValidator().validate(location).isEmpty());
        assertTrue(FACTORY.getValidator().validate(
            new LocationDto("12 Rue Atlas", "Rabat", "Rabat", "Morocco", "-1:00")
        ).isEmpty());
        assertTrue(FACTORY.getValidator().validate(new UserUpdateDto(null, null, null, null, null)).isEmpty());
        assertTrue(FACTORY.getValidator().validate(
            new UserCreateDto("Ms", "Sara", "Amrani", "sara@example.com", null, location)
        ).isEmpty());
    }

    @Test
    void rejectsInvalidLocationAndNestedValues() {
        LocationDto invalid = new LocationDto("abc", "R", "R", "R", "+7:99");
        assertFalse(FACTORY.getValidator().validate(invalid).isEmpty());
        assertFalse(FACTORY.getValidator().validate(
            new UserCreateDto("Ms", "Sara", "Amrani", "sara@example.com", null, invalid)
        ).isEmpty());
        assertFalse(FACTORY.getValidator().validate(
            new UserUpdateDto(null, null, null, null, invalid)
        ).isEmpty());
        Location entity = new Location();
        entity.setStreet("abc");
        assertFalse(FACTORY.getValidator().validate(entity).isEmpty());
    }
}
