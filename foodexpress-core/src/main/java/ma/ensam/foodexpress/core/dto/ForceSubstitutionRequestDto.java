package ma.ensam.foodexpress.core.dto;

import ma.ensam.foodexpress.core.validation.ValidSubstitution;

@ValidSubstitution
public record ForceSubstitutionRequestDto(
        Long orderId,
        String replacementDescription,
        String justification
) {}
