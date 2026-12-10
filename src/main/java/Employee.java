import java.util.Objects;

/**
 * Клас для опису працівника
 * Містить ПІБ, посаду, зарплату та стаж роботи
 */
public class Employee {
    private String fullName;
    private String position;
    private double salary;
    private int experience;

    /**
     * Створює новий об'єкт працівника
     *
     * @param fullName ПІБ працівника
     * @param position посада
     * @param salary зарплата
     * @param experience стаж роботи (років)
     */
    public Employee(String fullName, String position,
                    double salary, int experience) {
        setFullName(fullName);
        setPosition(position);
        setSalary(salary);
        setExperience(experience);
    }

    /**
     * Повертає ПІБ працівника
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Встановлює ПІБ працівника
     *
     * @throws IllegalArgumentException якщо ПІБ порожнє
     */
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("ПІБ не може бути порожнім");
        }
        this.fullName = fullName.trim();
    }

    /**
     * Повертає посаду працівника
     */
    public String getPosition() {
        return position;
    }

    /**
     * Встановлює посаду працівника
     *
     * @throws IllegalArgumentException якщо посада порожня
     */
    public void setPosition(String position) {
        if (position == null || position.trim().isEmpty()) {
            throw new IllegalArgumentException("Посада не може бути порожньою");
        }
        this.position = position.trim();
    }

    /**
     * Повертає зарплату працівника
     */
    public double getSalary() {
        return salary;
    }

    /**
     * Встановлює зарплату працівника
     *
     * @throws IllegalArgumentException якщо зарплата від'ємна
     */
    public void setSalary(double salary) {
        if (salary < 0) {
            throw new IllegalArgumentException("Зарплата не може бути від'ємною");
        }
        this.salary = salary;
    }

    /**
     * Повертає стаж роботи (років)
     */
    public int getExperience() {
        return experience;
    }

    /**
     * Встановлює стаж роботи (років)
     *
     * @throws IllegalArgumentException якщо стаж від'ємний
     */
    public void setExperience(int experience) {
        if (experience < 0) {
            throw new IllegalArgumentException("Стаж не може бути від'ємним");
        }
        this.experience = experience;
    }

    /**
     * Повертає текстове представлення працівника
     *
     * @return інформація про працівника
     */
    @Override
    public String toString() {
        return "Employee{fullName='" + fullName
                + "', position='" + position
                + "', salary=" + salary
                + ", experience=" + experience + "}";
    }

    /**
     * Порівнює двох працівників за значеннями всіх полів
     *
     * @param obj об'єкт для порівняння
     * @return true, якщо всі поля однакові
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Employee other = (Employee) obj;

        return Double.compare(salary, other.salary) == 0
                && experience == other.experience
                && Objects.equals(fullName, other.fullName)
                && Objects.equals(position, other.position);
    }

    /**
     * Повертає хеш-код, узгоджений з equals
     *
     * @return хеш-код працівника
     */
    @Override
    public int hashCode() {
        return Objects.hash(fullName, position, salary, experience);
    }
}