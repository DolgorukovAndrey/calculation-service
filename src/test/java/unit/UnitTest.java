package unit;

import Main.entity.payments.Payments;
import Main.entity.workers.Career;
import Main.repository.days.NonWorkingDaysRepository;
import Main.repository.days.WorkingDaysRepository;
import Main.repository.payments.PaymentsRepository;
import Main.repository.workers.CareerRepository;
import Main.repository.workers.EmployeeRepository;
import Main.service.CalculationsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UnitTest {

    @Mock
    private CareerRepository careerRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private WorkingDaysRepository workingDaysRepository;
    @Mock
    private NonWorkingDaysRepository nonWorkingDaysRepository;
    @Mock
    private PaymentsRepository paymentsRepository;

    @InjectMocks
    private CalculationsService calculationsService;


    @Test
    void calculatePayments_ShouldReturnCorrectAmount1() {
        Career career = new Career();
        career.setSalary(500);
        when(careerRepository.findActualByEmployeeId(1)).thenReturn(career);
        when(workingDaysRepository.findByEmployeeIdMonth(eq(1), any(), any())).thenReturn(160);
        when(nonWorkingDaysRepository.countForPayDays(eq(1), any(), any())).thenReturn(0);
        float result = calculationsService.calculatePayments(1, LocalDate.of(2026, 11, 1));
        assertEquals(80000, result, "Сумма должна быть 80000");
        verify(paymentsRepository, times(1)).save(any());
    }

    @Test
    void calculatePayments_ShouldReturnCorrectAmount2() {
        Career career = new Career();
        career.setSalary(500);
        when(careerRepository.findActualByEmployeeId(1)).thenReturn(career);
        when(workingDaysRepository.findByEmployeeIdMonth(eq(1), any(), any())).thenReturn(160);
        when(nonWorkingDaysRepository.countForPayDays(eq(1), any(), any())).thenReturn(2);
        float result = calculationsService.calculatePayments(1, LocalDate.of(2026, 11, 1));
        assertEquals(88000, result, "Сумма должна быть 88000");
        verify(paymentsRepository, times(1)).save(any());
    }

    @Test
    void calculatePayments_WhenNoCareer_ShouldThrowException() {
        when(careerRepository.findActualByEmployeeId(1)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            calculationsService.calculatePayments(1, LocalDate.now());
        });
        assertEquals("У сотрудника нет актуальной должности", exception.getMessage());
        verify(paymentsRepository, never()).save(any());
    }

    @Test
    void calculatePayments_WhenNoFirstStartDate_ShouldThrowException() {
        when(careerRepository.findFirstStartDate(1)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            calculationsService.calculateRemainingVacation(1, 2026);
        });
        assertEquals("У сотрудника с ID 1 нет записей о карьере (или не указана дата приема)", exception.getMessage());

    }


    @Test
    void calculateRemainingVacation_WhenLessThan6Months_ShouldReturnZero() {
        LocalDate twoMonthsAgo = LocalDate.now().minusMonths(2);
        when(careerRepository.findFirstStartDate(1)).thenReturn(twoMonthsAgo);
        int result = calculationsService.calculateRemainingVacation(1, 2026);
        assertEquals(0, result, "Если стаж меньше 6 месяцев, отпуск равен 0");
    }



    @Test
    void calculateRemainingVacation_test1() {
        LocalDate date = LocalDate.now().minusMonths(12);
        when(careerRepository.findFirstStartDate(1)).thenReturn(date);
        when(nonWorkingDaysRepository.countVacationDays(1, 2026)).thenReturn(12);
        int result = calculationsService.calculateRemainingVacation(1, 2026);
        assertEquals(16, result, "Остаток отпуска должен быть 16 дней");
    }

    @Test
    void calculateRemainingVacation_test2() {
        LocalDate date = LocalDate.now().minusMonths(12);
        when(careerRepository.findFirstStartDate(1)).thenReturn(date);
        when(nonWorkingDaysRepository.countVacationDays(1, 2026)).thenReturn(28);
        int result = calculationsService.calculateRemainingVacation(1, 2026);
        assertEquals(0, result, "Остаток отпуска должен быть 0 дней");
    }

    @Test
    void calculateRemainingVacation_test3() {
        LocalDate date = LocalDate.now().minusMonths(12);
        when(careerRepository.findFirstStartDate(1)).thenReturn(date);
        when(nonWorkingDaysRepository.countVacationDays(1, 2026)).thenReturn(0);
        int result = calculationsService.calculateRemainingVacation(1, 2026);
        assertEquals(28, result, "Остаток отпуска должен быть 28 дней");
    }

    @Test
    void calculateRemainingVacation_exactly6Months_notZero() {
        LocalDate date = LocalDate.now().minusMonths(6);
        when(careerRepository.findFirstStartDate(1)).thenReturn(date);
        when(nonWorkingDaysRepository.countVacationDays(1, 2026)).thenReturn(0);

        int result = calculationsService.calculateRemainingVacation(1, 2026);

        assertEquals(28, result, "Ровно 6 месяцев стажа — отпуск уже начисляется");
    }

    @Test
    void calculateAll_skipsBrokenEmployee_processesOthers() {
        when(employeeRepository.findActiveEmployeeId()).thenReturn(List.of(1, 2));

        Career career = new Career();
        career.setSalary(500);
        when(careerRepository.findActualByEmployeeId(2)).thenReturn(career);
        when(workingDaysRepository.findByEmployeeIdMonth(eq(2), any(), any())).thenReturn(160);
        when(nonWorkingDaysRepository.countForPayDays(eq(2), any(), any())).thenReturn(0);

        calculationsService.calculateAll(LocalDate.of(2026, 11, 1));


        verify(paymentsRepository, times(1)).save(any(Payments.class));
    }

    @Test
    void calculateAll_whenNoActiveEmployees_throws() {
        when(employeeRepository.findActiveEmployeeId()).thenReturn(null);

        assertThrows(RuntimeException.class,
                () -> calculationsService.calculateAll(LocalDate.of(2026, 11, 1)));
        verify(paymentsRepository, never()).save(any());
    }

    @Test
    void calculateAll_whenOneNoValidEmployees() {
        List<Integer> ids = List.of(1, 2, 3);
        Career career = new Career();
        career.setSalary(500);
        when(employeeRepository.findActiveEmployeeId()).thenReturn(ids);

        when(careerRepository.findActualByEmployeeId(1)).thenReturn(career);
        when(workingDaysRepository.findByEmployeeIdMonth(eq(1), any(), any())).thenReturn(100);
        when(nonWorkingDaysRepository.countForPayDays(eq(1), any(), any())).thenReturn(0);

        when(careerRepository.findActualByEmployeeId(2)).thenReturn(null); // сотрудник 2 сломается здесь

        when(careerRepository.findActualByEmployeeId(3)).thenReturn(career);
        when(workingDaysRepository.findByEmployeeIdMonth(eq(3), any(), any())).thenReturn(160);
        when(nonWorkingDaysRepository.countForPayDays(eq(3), any(), any())).thenReturn(0);

        calculationsService.calculateAll(LocalDate.of(2026, 11, 1));

        verify(paymentsRepository, times(2)).save(any(Payments.class));
    }

    @Test
    void calculateAll_test() {
        List<Integer> ids = List.of(1, 2, 3);
        Career career = new Career();
        career.setSalary(500);
        when(employeeRepository.findActiveEmployeeId()).thenReturn(ids);

        when(careerRepository.findActualByEmployeeId(1)).thenReturn(career);
        when(workingDaysRepository.findByEmployeeIdMonth(eq(1), any(), any())).thenReturn(100);
        when(nonWorkingDaysRepository.countForPayDays(eq(1), any(), any())).thenReturn(0);

        when(careerRepository.findActualByEmployeeId(3)).thenReturn(career);
        when(workingDaysRepository.findByEmployeeIdMonth(eq(3), any(), any())).thenReturn(160);
        when(nonWorkingDaysRepository.countForPayDays(eq(3), any(), any())).thenReturn(0);

        calculationsService.calculateAll(LocalDate.of(2026, 11, 1));
        ArgumentCaptor<Payments> captor = ArgumentCaptor.forClass(Payments.class);
        verify(paymentsRepository, times(2)).save(captor.capture());
        List<Payments> saved = captor.getAllValues();

        Payments forId1 = saved.get(0);
        assertEquals(1, forId1.getEmployeeId());
        assertEquals(50000, forId1.getAmount(), "500 * 100/160 = 50000");

        Payments forId3 = saved.get(1);
        assertEquals(3, forId3.getEmployeeId());
        assertEquals(80000, forId3.getAmount(), "500 * 160/160 = 80000");

    }

    @Test
    void calculatePayments_savesPaymentWithCorrectFields() {
        Career career = new Career();
        career.setSalary(500);
        when(careerRepository.findActualByEmployeeId(1)).thenReturn(career);
        when(workingDaysRepository.findByEmployeeIdMonth(eq(1), any(), any())).thenReturn(160);
        when(nonWorkingDaysRepository.countForPayDays(eq(1), any(), any())).thenReturn(0);

        calculationsService.calculatePayments(1, LocalDate.of(2026, 11, 1));

        ArgumentCaptor<Payments> captor = ArgumentCaptor.forClass(Payments.class);
        verify(paymentsRepository).save(captor.capture());
        Payments saved = captor.getValue();

        assertEquals(1, saved.getEmployeeId());
        assertEquals(LocalDate.of(2026, 10, 1), saved.getStartDate());
        assertEquals(LocalDate.of(2026, 10, 31), saved.getEndDate());
        assertEquals(80000, saved.getAmount());
    }

    @Test
    void getPayments_delegatesToRepository() {
        List<Payments> expected = List.of();
        when(paymentsRepository.findAll()).thenReturn(expected);
        assertSame(expected, calculationsService.getPayments());
    }
}