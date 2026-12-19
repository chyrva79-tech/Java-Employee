import java.util.Objects;

public class FullTimeEmployee extends Employee {
    private static final int MAX_VACATION_DAYS = 60;

    private int vacationDays;
    private double annualBonus;

    public FullTimeEmployee(String fullName, Position position, double salary,
                            int experience, int age, String email,
                            int vacationDays, double annualBonus) {
        super(fullName, position, salary, experience, age, email);
        setVacationDays(vacationDays);
        setAnnualBonus(annualBonus);
    }

    public FullTimeEmployee(FullTimeEmployee other) {
        super(other);
        setVacationDays(other.vacationDays);
        setAnnualBonus(other.annualBonus);
    }

    public int getVacationDays() {
        return vacationDays;
    }

    public void setVacationDays(int vacationDays) {
        if (vacationDays < 0 || vacationDays > MAX_VACATION_DAYS) {
            throw new IllegalArgumentException("Днів відпустки має бути від 0 до "
                    + MAX_VACATION_DAYS);
        }
        this.vacationDays = vacationDays;
    }

    public double getAnnualBonus() {
        return annualBonus;
    }

    public void setAnnualBonus(double annualBonus) {
        if (!Double.isFinite(annualBonus) || annualBonus < 0) {
            throw new IllegalArgumentException("Премія не може бути від'ємною");
        }
        this.annualBonus = annualBonus;
    }

    @Override
    public String getTypeName() {
        return "Штатний працівник";
    }

    @Override
    public double calculateAnnualIncome() {
        return super.calculateAnnualIncome() + annualBonus;
    }

    @Override
    public Employee copy() {
        return new FullTimeEmployee(this);
    }

    @Override
    public String toFileString() {
        return super.toFileString() + ";" + vacationDays + ";" + annualBonus;
    }

    @Override
    public String toString() {
        return "FullTimeEmployee{fullName='" + getFullName()
                + "', position='" + getPosition().getTitle()
                + "', salary=" + getSalary()
                + ", experience=" + getExperience()
                + ", age=" + getAge()
                + ", email='" + getEmail()
                + "', vacationDays=" + vacationDays
                + ", annualBonus=" + annualBonus
                + ", uuid=" + getUuid() + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        FullTimeEmployee other = (FullTimeEmployee) obj;
        return vacationDays == other.vacationDays
                && Double.compare(annualBonus, other.annualBonus) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), vacationDays, annualBonus);
    }
}