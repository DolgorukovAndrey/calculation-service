package Main.repository.days;

import Main.entity.days.NonWorkingDays;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface NonWorkingDaysRepository extends JpaRepository<NonWorkingDays, Long> {
    @Query(value = "SELECT COALESCE(SUM(end_date - start_date + 1), 0) " +
            "FROM non_working_days " +
            "WHERE employee_id = :employeeId " +
            "AND reason = 'Отпуск' " +
            "AND EXTRACT(YEAR FROM start_date) = :year", nativeQuery = true)
    Integer countVacationDays(@Param("employeeId") Integer employeeId, @Param("year") Integer year);

    @Query(value = "SELECT COALESCE(SUM(" +
            "LEAST(COALESCE(end_date, CURRENT_DATE), :endDate) - " +
            "GREATEST(start_date, :startDate) + 1" +
            "), 0) " +
            "FROM non_working_days " +
            "WHERE employee_id = :employeeId " +
            "AND (reason = 'Отпуск' OR reason = 'Больничный') " +
            "AND start_date <= :endDate " +
            "AND COALESCE(end_date, CURRENT_DATE) >= :startDate", nativeQuery = true)
    Integer countForPayDays(@Param("employeeId") Integer employeeId,
                            @Param("startDate") LocalDate startDate,
                            @Param("endDate") LocalDate endDate);
}
