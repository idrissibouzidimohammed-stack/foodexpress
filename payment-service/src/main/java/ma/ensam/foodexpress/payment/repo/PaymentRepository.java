package ma.ensam.foodexpress.payment.repo;

import ma.ensam.foodexpress.contracts.enums.PaymentStatus;
import ma.ensam.foodexpress.payment.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByStatus(PaymentStatus status);

    @Query("SELECT COALESCE(SUM(p.commissionAmount), 0) FROM Payment p WHERE p.restaurantId = :restaurantId AND p.billingMonth = :month")
    BigDecimal sumMonthlyCommission(@Param("restaurantId") Long restaurantId, @Param("month") String month);
}
