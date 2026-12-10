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
}
