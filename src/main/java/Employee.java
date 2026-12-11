import java.util.Objects;

/**
 * Базовий клас для опису працівника
 * Містить ПІБ, посаду, зарплату, стаж роботи, вік та електронну пошту
 * Похідні класи: ContractEmployee, FullTimeEmployee
 */
public class Employee {
    private static final int MIN_AGE = 16;
    private static final int MAX_AGE = 100;
    private static final int MAX_EXPERIENCE = 70;
    private static final int MAX_TEXT_LENGTH = 100;

    private String fullName;
    private Position position;
    private double salary;
    private int experience;
    private int age;
    private String email;

    /**
     * Створює новий об'єкт працівника
     *
     * @param fullName ПІБ працівника
     * @param position посада (значення переліку Position)
     * @param salary зарплата
     * @param experience стаж роботи (років)
     * @param age вік працівника
     * @param email електронна пошта
     * @throws IllegalArgumentException якщо хоча б один параметр некоректний
     */
    public Employee(String fullName, Position position, double salary,
                    int experience, int age, String email) {
        setFullName(fullName);
        setPosition(position);
        setSalary(salary);
        setExperience(experience);
        setAge(age);
        setEmail(email);
    }

    /**
     * Конструктор копіювання: створює нового працівника
     * з такими самими значеннями полів, як в іншого
     *
     * @param other працівник, якого копіюємо
     * @throws IllegalArgumentException якщо other дорівнює null
     */
    public Employee(Employee other) {
        this(requireNotNull(other).fullName, other.position, other.salary,
                other.experience, other.age, other.email);
    }

    /**
     * Перевіряє, що об'єкт для копіювання не null
     *
     * @param other об'єкт для перевірки
     * @return той самий об'єкт
     * @throws IllegalArgumentException якщо other дорівнює null
     */
    private static Employee requireNotNull(Employee other) {
        if (other == null) {
            throw new IllegalArgumentException(
                    "Не можна скопіювати порожнього працівника");
        }
        return other;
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
     * @throws IllegalArgumentException якщо ПІБ порожнє або задовге
     */
    public void setFullName(String fullName) {
        this.fullName = checkText(fullName, "ПІБ");
    }

    /**
     * Повертає посаду працівника
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Встановлює посаду працівника
     *
     * @throws IllegalArgumentException якщо посаду не вказано (null)
     */
    public void setPosition(Position position) {
        if (position == null) {
            throw new IllegalArgumentException("Посаду не вказано");
        }
        this.position = position;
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
     * @throws IllegalArgumentException якщо зарплата від'ємна або не є числом
     */
    public void setSalary(double salary) {
        if (!Double.isFinite(salary) || salary < 0) {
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
     * @throws IllegalArgumentException якщо стаж поза межами 0..70
     */
    public void setExperience(int experience) {
        if (experience < 0 || experience > MAX_EXPERIENCE) {
            throw new IllegalArgumentException(
                    "Стаж має бути від 0 до " + MAX_EXPERIENCE + " років");
        }
        this.experience = experience;
    }

    /**
     * Повертає вік працівника
     */
    public int getAge() {
        return age;
    }

    /**
     * Встановлює вік працівника
     *
     * @throws IllegalArgumentException якщо вік поза межами 16..100
     */
    public void setAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException(
                    "Вік має бути від " + MIN_AGE + " до " + MAX_AGE);
        }
        this.age = age;
    }

    /**
     * Повертає електронну пошту працівника
     */
    public String getEmail() {
        return email;
    }

    /**
     * Встановлює електронну пошту працівника
     * Пошта повинна мати вигляд name@domain.zone без пробілів
     *
     * @throws IllegalArgumentException якщо пошта порожня або некоректна
     */
    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email не може бути порожнім");
        }

        String value = email.trim();
        int atIndex = value.indexOf('@');
        int dotIndex = value.lastIndexOf('.');

        if (value.contains(" ") || atIndex <= 0
                || atIndex != value.lastIndexOf('@')
                || dotIndex < atIndex + 2
                || dotIndex == value.length() - 1) {
            throw new IllegalArgumentException(
                    "Некоректний email (приклад: name@gmail.com)");
        }
        this.email = value;
    }

    /**
     * Перевіряє текстове поле: не порожнє і не довше 100 символів
     *
     * @param value значення для перевірки
     * @param fieldName назва поля для повідомлення про помилку
     * @return значення без зайвих пробілів
     * @throws IllegalArgumentException якщо значення некоректне
     */
    private static String checkText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Поле \"" + fieldName + "\" не може бути порожнім");
        }
        if (value.trim().length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException("Поле \"" + fieldName
                    + "\" не може бути довшим за " + MAX_TEXT_LENGTH + " символів");
        }
        return value.trim();
    }

    /**
     * Повертає назву типу працівника для виведення
     * Перевизначається в похідних класах
     *
     * @return назва типу
     */
    public String getTypeName() {
        return "Працівник";
    }

    /**
     * Обчислює річний дохід працівника: зарплата за 12 місяців
     * Перевизначається в похідних класах
     *
     * @return річний дохід
     */
    public double calculateAnnualIncome() {
        return salary * 12;
    }

    /**
     * Створює копію працівника того самого класу
     * Перевизначається в похідних класах, щоб копія мала їхній тип
     *
     * @return новий об'єкт з такими самими значеннями полів
     */
    public Employee copy() {
        return new Employee(this);
    }

    /**
     * Повертає рядок для запису об'єкта у файл
     * Формат: Тип;ПІБ;ПОСАДА;зарплата;стаж;вік;email
     * Похідні класи дописують у кінець свої поля
     *
     * @return рядок для файлу
     */
    public String toFileString() {
        return getClass().getSimpleName() + ";" + clean(fullName) + ";"
                + position.name() + ";" + salary + ";" + experience + ";"
                + age + ";" + clean(email);
    }

    /**
     * Замінює символ-роздільник ';' на ',', щоб не зламати формат файлу
     *
     * @param value текст для перевірки
     * @return текст без символу ';'
     */
    protected static String clean(String value) {
        return value.replace(';', ',');
    }

    /**
     * Повертає текстове представлення працівника
     *
     * @return інформація про працівника
     */
    @Override
    public String toString() {
        return "Employee{fullName='" + fullName
                + "', position='" + position.getTitle()
                + "', salary=" + salary
                + ", experience=" + experience
                + ", age=" + age
                + ", email='" + email + "'}";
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
                && age == other.age
                && Objects.equals(fullName, other.fullName)
                && position == other.position
                && Objects.equals(email, other.email);
    }

    /**
     * Повертає хеш-код, узгоджений з equals
     *
     * @return хеш-код працівника
     */
    @Override
    public int hashCode() {
        return Objects.hash(fullName, position, salary, experience, age, email);
    }
}