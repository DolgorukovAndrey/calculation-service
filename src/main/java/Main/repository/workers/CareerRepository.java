package Main.repository.workers;

import Main.entity.workers.Career;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface CareerRepository extends JpaRepository<Career, Long> {
    @Query(value = "SELECT start_date FROM career WHERE employee_id = :employeeId ORDER BY start_date ASC LIMIT 1", nativeQuery = true)
    LocalDate findFirstStartDate(@Param("employeeId") Integer employeeId);

    @Query("SELECT c FROM Career c WHERE c.employeeId = :employeeId AND c.endDate IS NULL")
    Career findActualByEmployeeId(@Param("employeeId") Integer employeeId);
}