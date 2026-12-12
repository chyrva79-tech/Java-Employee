import java.util.Objects;

/**
 * Штатний працівник (похідний клас від Employee)
 * Додатково містить кількість днів відпустки та річну премію
 */
public class FullTimeEmployee extends Employee {
    private static final int MAX_VACATION_DAYS = 60;

    private int vacationDays;
    private double annualBonus;

    /**
     * Створює штатного працівника
     *
     * @param fullName ПІБ працівника
     * @param position посада
     * @param salary зарплата за місяць
     * @param experience стаж роботи (років)
     * @param age вік працівника
     * @param email електронна пошта
     * @param vacationDays днів відпустки на рік
     * @param annualBonus річна премія
     * @throws IllegalArgumentException якщо хоча б один параметр некоректний
     */
    public FullTimeEmployee(String fullName, Position position, double salary,
                            int experience, int age, String email,
                            int vacationDays, double annualBonus) {
        super(fullName, position, salary, experience, age, email);
        setVacationDays(vacationDays);
        setAnnualBonus(annualBonus);
    }

    /**
     * Конструктор копіювання
     *
     * @param other штатний працівник, якого копіюємо
     * @throws IllegalArgumentException якщо other дорівнює null
     */
    public FullTimeEmployee(FullTimeEmployee other) {
        super(other);
        setVacationDays(other.vacationDays);
        setAnnualBonus(other.annualBonus);
    }

    /**
     * Повертає кількість днів відпустки на рік
     *
     * @return днів відпустки
     */
    public int getVacationDays() {
        return vacationDays;
    }

    /**
     * Встановлює кількість днів відпустки на рік
     *
     * @param vacationDays днів відпустки
     * @throws IllegalArgumentException якщо значення поза межами 0..60
     */
    public void setVacationDays(int vacationDays) {
        if (vacationDays < 0 || vacationDays > MAX_VACATION_DAYS) {
            throw new IllegalArgumentException("Днів відпустки має бути від 0 до "
                    + MAX_VACATION_DAYS);
        }
        this.vacationDays = vacationDays;
    }

    /**
     * Повертає річну премію
     *
     * @return річна премія
     */
    public double getAnnualBonus() {
        return annualBonus;
    }

    /**
     * Встановлює річну премію
     *
     * @param annualBonus річна премія
     * @throws IllegalArgumentException якщо премія від'ємна або не є числом
     */
    public void setAnnualBonus(double annualBonus) {
        if (!Double.isFinite(annualBonus) || annualBonus < 0) {
            throw new IllegalArgumentException("Премія не може бути від'ємною");
        }
        this.annualBonus = annualBonus;
    }

    /**
     * Повертає назву типу працівника
     *
     * @return назва типу
     */
    @Override
    public String getTypeName() {
        return "Штатний працівник";
    }

    /**
     * Річний дохід: зарплата за 12 місяців плюс річна премія
     *
     * @return річний дохід
     */
    @Override
    public double calculateAnnualIncome() {
        return super.calculateAnnualIncome() + annualBonus;
    }

    /**
     * Створює копію штатного працівника
     *
     * @return новий об'єкт FullTimeEmployee
     */
    @Override
    public Employee copy() {
        return new FullTimeEmployee(this);
    }

    /**
     * Повертає рядок для запису у файл:
     * поля Employee + днів відпустки + річна премія
     *
     * @return рядок для файлу
     */
    @Override
    public String toFileString() {
        return super.toFileString() + ";" + vacationDays + ";" + annualBonus;
    }

    /**
     * Повертає текстове представлення штатного працівника
     *
     * @return інформація про працівника
     */
    @Override
    public String toString() {
        return "FullTimeEmployee{fullName='" + getFullName()
                + "', position='" + getPosition().getTitle()
                + "', salary=" + getSalary()
                + ", experience=" + getExperience()
                + ", age=" + getAge()
                + ", email='" + getEmail()
                + "', vacationDays=" + vacationDays
                + ", annualBonus=" + annualBonus + "}";
    }

    /**
     * Порівнює штатних працівників за значеннями всіх полів
     *
     * @param obj об'єкт для порівняння
     * @return true, якщо всі поля однакові
     */
    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        FullTimeEmployee other = (FullTimeEmployee) obj;
        return vacationDays == other.vacationDays
                && Double.compare(annualBonus, other.annualBonus) == 0;
    }

    /**
     * Повертає хеш-код, узгоджений з equals
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), vacationDays, annualBonus);
    }
}