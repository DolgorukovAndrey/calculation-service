package Main.repository.payments;

import Main.entity.payments.Payments;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PaymentsRepository extends JpaRepository<Payments, Long> {
    @Query("SELECT p FROM Payments p WHERE p.employeeId = :employeeId")
    List<Payments> findAllByEmployeeId(@Param("employeeId") Integer employeeId);
}

