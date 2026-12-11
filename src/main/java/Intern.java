import java.util.Objects;

/**
 * Стажер (похідний клас від ContractEmployee)
 * Стажер працює за контрактом, навчається в університеті
 * та отримує від компанії щомісячну стипендію на навчання
 */
public class Intern extends ContractEmployee {
    private static final int MAX_UNIVERSITY_LENGTH = 100;

    private String university;
    private double stipend;

    /**
     * Створює стажера
     *
     * @param fullName ПІБ стажера
     * @param position посада
     * @param salary зарплата за місяць
     * @param experience стаж роботи (років)
     * @param age вік стажера
     * @param email електронна пошта
     * @param contractMonths строк контракту (місяців)
     * @param company компанія-замовник
     * @param university університет, де навчається стажер
     * @param stipend щомісячна стипендія від компанії
     * @throws IllegalArgumentException якщо хоча б один параметр некоректний
     */
    public Intern(String fullName, Position position, double salary,
                  int experience, int age, String email,
                  int contractMonths, String company,
                  String university, double stipend) {
        super(fullName, position, salary, experience, age, email,
                contractMonths, company);
        setUniversity(university);
        setStipend(stipend);
    }

    /**
     * Конструктор копіювання
     *
     * @param other стажер, якого копіюємо
     * @throws IllegalArgumentException якщо other дорівнює null
     */
    public Intern(Intern other) {
        super(other);
        setUniversity(other.university);
        setStipend(other.stipend);
    }

    /**
     * Повертає університет стажера
     *
     * @return назва університету
     */
    public String getUniversity() {
        return university;
    }

    /**
     * Встановлює університет стажера
     *
     * @param university назва університету
     * @throws IllegalArgumentException якщо назва порожня або задовга
     */
    public void setUniversity(String university) {
        if (university == null || university.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва університету не може бути порожньою");
        }
        if (university.trim().length() > MAX_UNIVERSITY_LENGTH) {
            throw new IllegalArgumentException("Назва університету не може бути довшою за "
                    + MAX_UNIVERSITY_LENGTH + " символів");
        }
        this.university = university.trim();
    }

    /**
     * Повертає щомісячну стипендію
     *
     * @return стипендія
     */
    public double getStipend() {
        return stipend;
    }

    /**
     * Встановлює щомісячну стипендію
     *
     * @param stipend стипендія
     * @throws IllegalArgumentException якщо стипендія від'ємна або не є числом
     */
    public void setStipend(double stipend) {
        if (!Double.isFinite(stipend) || stipend < 0) {
            throw new IllegalArgumentException("Стипендія не може бути від'ємною");
        }
        this.stipend = stipend;
    }

    /**
     * Повертає назву типу працівника
     *
     * @return назва типу
     */
    @Override
    public String getTypeName() {
        return "Стажер";
    }

    /**
     * Річний дохід: дохід за контрактом плюс стипендія
     * за ті самі місяці контракту (не більше 12)
     *
     * @return річний дохід
     */
    @Override
    public double calculateAnnualIncome() {
        return super.calculateAnnualIncome()
                + stipend * Math.min(getContractMonths(), 12);
    }

    /**
     * Створює копію стажера
     *
     * @return новий об'єкт Intern
     */
    @Override
    public Employee copy() {
        return new Intern(this);
    }

    /**
     * Повертає рядок для запису у файл:
     * поля ContractEmployee + університет + стипендія
     *
     * @return рядок для файлу
     */
    @Override
    public String toFileString() {
        return super.toFileString() + ";" + clean(university) + ";" + stipend;
    }

    /**
     * Повертає текстове представлення стажера
     *
     * @return інформація про стажера
     */
    @Override
    public String toString() {
        return "Intern{fullName='" + getFullName()
                + "', position='" + getPosition().getTitle()
                + "', salary=" + getSalary()
                + ", experience=" + getExperience()
                + ", age=" + getAge()
                + ", email='" + getEmail()
                + "', contractMonths=" + getContractMonths()
                + ", company='" + getCompany()
                + "', university='" + university
                + "', stipend=" + stipend + "}";
    }

    /**
     * Порівнює стажерів за значеннями всіх полів
     *
     * @param obj об'єкт для порівняння
     * @return true, якщо всі поля однакові
     */
    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        Intern other = (Intern) obj;
        return Objects.equals(university, other.university)
                && Double.compare(stipend, other.stipend) == 0;
    }

    /**
     * Повертає хеш-код, узгоджений з equals
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), university, stipend);
    }
}