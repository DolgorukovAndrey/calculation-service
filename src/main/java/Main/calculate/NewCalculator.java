package Main.calculate;

public class NewCalculator implements PaymentCalculator{

    @Override
    public float calculate(CalcullatorData cd) {
        int workingSumm = cd.salary * cd.hours;
        int nonWorkingSumm = cd.salary * cd.nonWorkingDays * 8;
        int summ = cd.salary + workingSumm + nonWorkingSumm;
        return (float) (summ + (summ * 0.1));
    }
}
