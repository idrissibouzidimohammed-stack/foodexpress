package ma.ensam.foodexpress.courier.repo;

import ma.ensam.foodexpress.courier.domain.Courier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourierRepository extends JpaRepository<Courier, Long> {
    List<Courier> findByZoneCodeAndAvailableTrueOrderByActiveOrdersCountAsc(String zoneCode);
    long countByZoneCodeAndAvailableTrue(String zoneCode);
}
