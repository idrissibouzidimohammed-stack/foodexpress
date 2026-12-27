package ma.ensam.foodexpress.core.rules;

import ma.ensam.foodexpress.core.dto.ForceSubstitutionRequestDto;
import ma.ensam.foodexpress.core.validation.SubstitutionJustificationValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RM-02: Custom Bean Validation requires mandatory justification (>= 10 chars) to force substitution.
 */
class RM02Test {
    private final SubstitutionJustificationValidator validator = new SubstitutionJustificationValidator();

    @Test
    void blankOrShortJustificationIsRejected() {
        assertFalse(validator.isValid(new ForceSubstitutionRequestDto(1L, "Sans arachides", ""), null));
        assertFalse(validator.isValid(new ForceSubstitutionRequestDto(1L, "Sans arachides", "court"), null));
    }

    @Test
    void validDetailedJustificationIsAccepted() {
        assertTrue(validator.isValid(
                new ForceSubstitutionRequestDto(1L, "Tofu grille", "Remplacement par tofu grille sans arachides"), null));
    }
}
