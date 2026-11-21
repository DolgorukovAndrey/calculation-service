package Main.entity.days;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Entity
@Table(name = "NonWorking_days")
public class NonWorkingDays {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "employee_id", nullable = false)
    private Integer employeeId;

    @NotNull(message = "Поле даты начала не может быть пустым")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @NotBlank(message = "Причина не рабочего дня не может быть пустой")
    @Size(min = 1, max = 250, message = "Причина не рабочего дня должна быть от 1 до 250 символов")
    @Column(name = "reason", length = 250)
    private String reason;

    public NonWorkingDays() {
    }

    public NonWorkingDays(Integer employeeId, LocalDate startDate, String reason) {
        this.employeeId = employeeId;
        this.startDate = startDate;
        this.endDate = null;
        this.reason = reason;
    }

    public NonWorkingDays(Integer employeeId, LocalDate startDate, LocalDate endDate, String reason) {
        this.employeeId = employeeId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Integer employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    @Override
    public String toString() {
        return "NonWorkingDays{" +
                "id=" + id +
                ", employeeId=" + employeeId +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", reason=" + reason + "}";
    }
}