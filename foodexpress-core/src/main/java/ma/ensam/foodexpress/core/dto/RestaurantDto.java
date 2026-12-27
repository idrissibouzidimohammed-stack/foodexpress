package ma.ensam.foodexpress.core.dto;

import java.math.BigDecimal;
import java.util.List;

public record RestaurantDto(
        Long id,
        String name,
        String zoneCode,
        String cuisine,
        String city,
        String plan,
        int capacityPerSlot,
        int avgPrepMinutes,
        BigDecimal rating,
        boolean suspended,
        List<String> excludedSafeNote
) {}
