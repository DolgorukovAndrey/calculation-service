package Main.repository.workers;

import Main.entity.workers.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    @Query("SELECT e.employeeId FROM Employee e WHERE e.workStatus = 'Трудоустроен' " +
            "AND e.addDate = (SELECT MAX(e2.addDate) FROM Employee e2 WHERE e2.employeeId = e.employeeId)")
    List<Integer> findActiveEmployeeId();
}
