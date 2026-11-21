package Main.repository.days;

import Main.entity.days.WorkingDays;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface WorkingDaysRepository extends JpaRepository<WorkingDays, Long> {
    @Query("SELECT COALESCE(SUM(w.countHours), 0) FROM WorkingDays w " +
            "WHERE w.employeeId = :employeeId " +
            "AND w.date >= :startDate " +
            "AND w.date <= :endDate")
    Integer findByEmployeeIdMonth(@Param("employeeId") Integer employeeId,
                                  @Param("startDate") LocalDate startDate,
                                  @Param("endDate") LocalDate endDate);
}
