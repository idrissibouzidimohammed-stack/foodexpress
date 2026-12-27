package ma.ensam.foodexpress.core.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * RM-02 custom Bean Validation constraint ensuring justification when forcing substitution.
 */
@Target({ElementType.TYPE, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SubstitutionJustificationValidator.class)
public @interface ValidSubstitution {
    String message() default "Une justification obligatoire d'au moins 10 caracteres est requise pour forcer une substitution (RM-02)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
