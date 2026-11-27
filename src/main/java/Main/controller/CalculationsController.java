package Main.controller;

import Main.entity.payments.Payments;
import Main.service.CalculationsService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class CalculationsController {

    private final CalculationsService calculationsService;

    public CalculationsController(CalculationsService calculationsService) {
        this.calculationsService = calculationsService;
    }

    @GetMapping("/vacation/{employeeId}")
    public Integer calculateVacation(@PathVariable Integer employeeId) {
        return calculationsService.calculateRemainingVacation(employeeId, LocalDate.now().getYear());
    }

    @GetMapping("/calculate/{employeeId}")
    public Float calculatePayments(@PathVariable Integer employeeId) {
        return calculationsService.calculatePayments(employeeId, LocalDate.now());
    }

    @GetMapping
    public List<Payments> getPayments(){
        return calculationsService.getPayments();
    }

    @GetMapping("/{employeeId}")
    public List<Payments> getPaymentsById(@PathVariable Integer employeeId){
        return calculationsService.getPaymentsByEmployeeId(employeeId);
    }

    @PostMapping("/fillAll")
    public void fillAll() {
        calculationsService.calculateAll(LocalDate.now());
    }

}