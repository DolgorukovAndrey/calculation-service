package Main.entity.payments;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Entity
@Table(name = "Payments")
public class Payments {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "employee_id", nullable = false)
    private Integer employeeId;

    @NotNull(message = "Поле даты начала периода не может быть пустым")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull(message = "Поле даты конца периода не может быть пустым")
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @NotNull(message = "Сумма выплат не может быть пустым")
    @Min(value = 0, message = "Сумма выплат должна быть больше 0")
    @Column(name = "amount", nullable = false)
    private Float amount;

    public Payments() {
    }

    public Payments(Integer employeeId, LocalDate startDate, LocalDate endDate, Float amount) {
        this.employeeId = employeeId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.amount = amount;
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

    public Float getAmount() {
        return amount;
    }

    public void setAmount(Float amount) {
        this.amount = amount;
    }

    @Override
    public String toString() {
        return "Payments{" +
                "id=" + id +
                ", employeeId=" + employeeId +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", amount=" + amount + "}";
    }
}

