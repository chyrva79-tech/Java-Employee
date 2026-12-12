import java.util.Objects;

/**
 * Працівник за контрактом (похідний клас від Employee)
 * Додатково містить строк контракту в місяцях та назву компанії-замовника
 */
public class ContractEmployee extends Employee {
    private static final int MIN_MONTHS = 1;
    private static final int MAX_MONTHS = 60;
    private static final int MAX_COMPANY_LENGTH = 100;

    private int contractMonths;
    private String company;

    /**
     * Створює працівника за контрактом
     *
     * @param fullName ПІБ працівника
     * @param position посада
     * @param salary зарплата за місяць
     * @param experience стаж роботи (років)
     * @param age вік працівника
     * @param email електронна пошта
     * @param contractMonths строк контракту (місяців)
     * @param company компанія-замовник
     * @throws IllegalArgumentException якщо хоча б один параметр некоректний
     */
    public ContractEmployee(String fullName, Position position, double salary,
                            int experience, int age, String email,
                            int contractMonths, String company) {
        super(fullName, position, salary, experience, age, email);
        setContractMonths(contractMonths);
        setCompany(company);
    }

    /**
     * Конструктор копіювання
     *
     * @param other працівник за контрактом, якого копіюємо
     * @throws IllegalArgumentException якщо other дорівнює null
     */
    public ContractEmployee(ContractEmployee other) {
        super(other);
        setContractMonths(other.contractMonths);
        setCompany(other.company);
    }

    /**
     * Повертає строк контракту (місяців)
     *
     * @return строк контракту
     */
    public int getContractMonths() {
        return contractMonths;
    }

    /**
     * Встановлює строк контракту (місяців)
     *
     * @param contractMonths строк контракту
     * @throws IllegalArgumentException якщо строк поза межами 1..60
     */
    public void setContractMonths(int contractMonths) {
        if (contractMonths < MIN_MONTHS || contractMonths > MAX_MONTHS) {
            throw new IllegalArgumentException("Строк контракту має бути від "
                    + MIN_MONTHS + " до " + MAX_MONTHS + " місяців");
        }
        this.contractMonths = contractMonths;
    }

    /**
     * Повертає компанію-замовника
     *
     * @return назва компанії
     */
    public String getCompany() {
        return company;
    }

    /**
     * Встановлює компанію-замовника
     *
     * @param company назва компанії
     * @throws IllegalArgumentException якщо назва порожня або задовга
     */
    public void setCompany(String company) {
        if (company == null || company.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва компанії не може бути порожньою");
        }
        if (company.trim().length() > MAX_COMPANY_LENGTH) {
            throw new IllegalArgumentException("Назва компанії не може бути довшою за "
                    + MAX_COMPANY_LENGTH + " символів");
        }
        this.company = company.trim();
    }

    /**
     * Повертає назву типу працівника
     *
     * @return назва типу
     */
    @Override
    public String getTypeName() {
        return "Працівник за контрактом";
    }

    /**
     * Річний дохід: зарплата лише за місяці контракту (не більше 12)
     *
     * @return річний дохід
     */
    @Override
    public double calculateAnnualIncome() {
        return getSalary() * Math.min(contractMonths, 12);
    }

    /**
     * Створює копію працівника за контрактом
     *
     * @return новий об'єкт ContractEmployee
     */
    @Override
    public Employee copy() {
        return new ContractEmployee(this);
    }

    /**
     * Повертає рядок для запису у файл:
     * поля Employee + строк контракту + компанія
     *
     * @return рядок для файлу
     */
    @Override
    public String toFileString() {
        return super.toFileString() + ";" + contractMonths + ";" + clean(company);
    }

    /**
     * Повертає текстове представлення працівника за контрактом
     *
     * @return інформація про працівника
     */
    @Override
    public String toString() {
        return "ContractEmployee{fullName='" + getFullName()
                + "', position='" + getPosition().getTitle()
                + "', salary=" + getSalary()
                + ", experience=" + getExperience()
                + ", age=" + getAge()
                + ", email='" + getEmail()
                + "', contractMonths=" + contractMonths
                + ", company='" + company + "'}";
    }

    /**
     * Порівнює працівників за контрактом за значеннями всіх полів
     *
     * @param obj об'єкт для порівняння
     * @return true, якщо всі поля однакові
     */
    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        ContractEmployee other = (ContractEmployee) obj;
        return contractMonths == other.contractMonths
                && Objects.equals(company, other.company);
    }

    /**
     * Повертає хеш-код, узгоджений з equals
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), contractMonths, company);
    }
}