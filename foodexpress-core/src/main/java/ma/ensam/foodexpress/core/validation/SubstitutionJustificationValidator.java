package ma.ensam.foodexpress.core.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ma.ensam.foodexpress.core.dto.ForceSubstitutionRequestDto;

public class SubstitutionJustificationValidator
        implements ConstraintValidator<ValidSubstitution, ForceSubstitutionRequestDto> {

    @Override
    public boolean isValid(ForceSubstitutionRequestDto value, ConstraintValidatorContext context) {
        if (value == null) return false;
        return value.justification() != null && value.justification().trim().length() >= 10;
    }
}
