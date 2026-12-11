import java.util.Objects;

/**
 * Керівник команди (похідний клас від FullTimeEmployee)
 * Штатний працівник, який керує командою підлеглих
 * і отримує щомісячну надбавку за кожного підлеглого
 */
public class Manager extends FullTimeEmployee {
    private static final int MIN_TEAM_SIZE = 1;
    private static final int MAX_TEAM_SIZE = 100;

    private int teamSize;
    private double bonusPerMember;

    /**
     * Створює керівника команди
     *
     * @param fullName ПІБ керівника
     * @param position посада
     * @param salary зарплата за місяць
     * @param experience стаж роботи (років)
     * @param age вік керівника
     * @param email електронна пошта
     * @param vacationDays днів відпустки на рік
     * @param annualBonus річна премія
     * @param teamSize кількість підлеглих
     * @param bonusPerMember щомісячна надбавка за одного підлеглого
     * @throws IllegalArgumentException якщо хоча б один параметр некоректний
     */
    public Manager(String fullName, Position position, double salary,
                   int experience, int age, String email,
                   int vacationDays, double annualBonus,
                   int teamSize, double bonusPerMember) {
        super(fullName, position, salary, experience, age, email,
                vacationDays, annualBonus);
        setTeamSize(teamSize);
        setBonusPerMember(bonusPerMember);
    }

    /**
     * Конструктор копіювання
     *
     * @param other керівник, якого копіюємо
     * @throws IllegalArgumentException якщо other дорівнює null
     */
    public Manager(Manager other) {
        super(other);
        setTeamSize(other.teamSize);
        setBonusPerMember(other.bonusPerMember);
    }

    /**
     * Повертає кількість підлеглих
     *
     * @return розмір команди
     */
    public int getTeamSize() {
        return teamSize;
    }

    /**
     * Встановлює кількість підлеглих
     *
     * @param teamSize розмір команди
     * @throws IllegalArgumentException якщо значення поза межами 1..100
     */
    public void setTeamSize(int teamSize) {
        if (teamSize < MIN_TEAM_SIZE || teamSize > MAX_TEAM_SIZE) {
            throw new IllegalArgumentException("Кількість підлеглих має бути від "
                    + MIN_TEAM_SIZE + " до " + MAX_TEAM_SIZE);
        }
        this.teamSize = teamSize;
    }

    /**
     * Повертає щомісячну надбавку за одного підлеглого
     *
     * @return надбавка
     */
    public double getBonusPerMember() {
        return bonusPerMember;
    }

    /**
     * Встановлює щомісячну надбавку за одного підлеглого
     *
     * @param bonusPerMember надбавка
     * @throws IllegalArgumentException якщо надбавка від'ємна або не є числом
     */
    public void setBonusPerMember(double bonusPerMember) {
        if (!Double.isFinite(bonusPerMember) || bonusPerMember < 0) {
            throw new IllegalArgumentException("Надбавка не може бути від'ємною");
        }
        this.bonusPerMember = bonusPerMember;
    }

    /**
     * Обчислює щомісячну надбавку за керування всією командою
     *
     * @return надбавка за команду на місяць
     */
    public double calculateTeamAllowance() {
        return teamSize * bonusPerMember;
    }

    /**
     * Повертає назву типу працівника
     *
     * @return назва типу
     */
    @Override
    public String getTypeName() {
        return "Керівник команди";
    }

    /**
     * Річний дохід: дохід штатного працівника
     * плюс надбавка за команду за 12 місяців
     *
     * @return річний дохід
     */
    @Override
    public double calculateAnnualIncome() {
        return super.calculateAnnualIncome() + calculateTeamAllowance() * 12;
    }

    /**
     * Створює копію керівника
     *
     * @return новий об'єкт Manager
     */
    @Override
    public Employee copy() {
        return new Manager(this);
    }

    /**
     * Повертає рядок для запису у файл:
     * поля FullTimeEmployee + кількість підлеглих + надбавка
     *
     * @return рядок для файлу
     */
    @Override
    public String toFileString() {
        return super.toFileString() + ";" + teamSize + ";" + bonusPerMember;
    }

    /**
     * Повертає текстове представлення керівника
     *
     * @return інформація про керівника
     */
    @Override
    public String toString() {
        return "Manager{fullName='" + getFullName()
                + "', position='" + getPosition().getTitle()
                + "', salary=" + getSalary()
                + ", experience=" + getExperience()
                + ", age=" + getAge()
                + ", email='" + getEmail()
                + "', vacationDays=" + getVacationDays()
                + ", annualBonus=" + getAnnualBonus()
                + ", teamSize=" + teamSize
                + ", bonusPerMember=" + bonusPerMember + "}";
    }

    /**
     * Порівнює керівників за значеннями всіх полів
     *
     * @param obj об'єкт для порівняння
     * @return true, якщо всі поля однакові
     */
    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        Manager other = (Manager) obj;
        return teamSize == other.teamSize
                && Double.compare(bonusPerMember, other.bonusPerMember) == 0;
    }

    /**
     * Повертає хеш-код, узгоджений з equals
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), teamSize, bonusPerMember);
    }
}