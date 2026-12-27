package ma.ensam.foodexpress.support.repo;

import ma.ensam.foodexpress.contracts.enums.ClaimCategory;
import ma.ensam.foodexpress.support.domain.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
    long countByRestaurantIdAndCategoryAndCreatedAtAfter(Long restaurantId, ClaimCategory category, Instant since);
    List<Claim> findByRestaurantIdOrderByCreatedAtDesc(Long restaurantId);
}
