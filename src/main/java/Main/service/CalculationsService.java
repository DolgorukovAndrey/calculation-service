package Main.service;

import Main.calculate.CalcullatorData;
import Main.calculate.PaymentCalculator;
import Main.calculate.StandardCalculator;
import Main.entity.workers.Career;
import Main.entity.payments.Payments;
import Main.repository.days.NonWorkingDaysRepository;
import Main.repository.days.WorkingDaysRepository;
import Main.repository.payments.PaymentsRepository;
import Main.repository.workers.CareerRepository;
import Main.repository.workers.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;


@Service
@Transactional
public class CalculationsService {
    private final CareerRepository careerRepository;
    private final EmployeeRepository employeeRepository;
    private final WorkingDaysRepository workingDaysRepository;
    private final NonWorkingDaysRepository nonWorkingDaysRepository;
    private final PaymentsRepository paymentsRepository;

    @Autowired
    public CalculationsService(CareerRepository careerRepository, EmployeeRepository employeeRepository,
            WorkingDaysRepository workingDaysRepository, NonWorkingDaysRepository nonWorkingDaysRepository,
            PaymentsRepository paymentsRepository) {
        this.careerRepository = careerRepository;
        this.employeeRepository = employeeRepository;
        this.workingDaysRepository = workingDaysRepository;
        this.nonWorkingDaysRepository = nonWorkingDaysRepository;
        this.paymentsRepository = paymentsRepository;
    }

    public Integer calculateRemainingVacation(Integer employeeId, Integer year) {
        LocalDate hireDate = careerRepository.findFirstStartDate(employeeId);
        if (hireDate == null) {
            throw new RuntimeException("У сотрудника с ID " + employeeId + " нет записей о карьере (или не указана дата приема)");
        }
        long months = ChronoUnit.MONTHS.between(hireDate, LocalDate.now());
        if (months < 6) {
            return 0;
        }
        int used = nonWorkingDaysRepository.countVacationDays(employeeId, year);
        return Math.max(0, 28 - used);
    }

    public Float calculatePayments(Integer employeeId,LocalDate dateСalculation){
        Career career = careerRepository.findActualByEmployeeId(employeeId);
        if (career == null) {
            throw new RuntimeException("У сотрудника нет актуальной должности");
        }
        LocalDate startDate = dateСalculation.minusMonths(1);
        LocalDate endDate = dateСalculation.minusDays(1);
        int salary = career.getSalary();
        int hours = workingDaysRepository.findByEmployeeIdMonth(employeeId, startDate, endDate);
        int nonWorkingSumm = nonWorkingDaysRepository.countForPayDays(employeeId, startDate, endDate);
        CalcullatorData cd = new CalcullatorData(salary,hours,nonWorkingSumm);
        PaymentCalculator sc = new StandardCalculator();
        float result = sc.calculate(cd);
        Payments payments = new Payments(employeeId, startDate, endDate, result);
        paymentsRepository.save(payments);
        return result;
    }

    public List<Payments> getPayments(){
        return paymentsRepository.findAll();
    }

    public List<Payments> getPaymentsByEmployeeId(Integer employeeId){
        return paymentsRepository.findAllByEmployeeId(employeeId);
    }

    public void calculateAll(LocalDate date) {
        List<Integer> activeId = employeeRepository.findActiveEmployeeId();
        if (activeId == null) {
            throw new RuntimeException("Трудоустроенных сотрудников нет");
        }
        float i = 0;
        for (Integer id : activeId) {
            try {
                i = calculatePayments(id, date);
            } catch (RuntimeException e){
                System.out.println("Сотрудник " + id + " пропущен: " + e.getMessage());
            }
        }
    }
}

