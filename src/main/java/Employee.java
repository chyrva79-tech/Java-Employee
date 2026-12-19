import java.text.Collator;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public abstract class Employee implements Comparable<Employee>, Identifiable {
    private static final Collator NAME_COLLATOR = createCollator();
    private static final int MIN_AGE = 16;
    private static final int MAX_AGE = 100;
    private static final int MAX_EXPERIENCE = 70;
    private static final int MAX_TEXT_LENGTH = 100;

    private final UUID uuid;
    private String fullName;
    private Position position;
    private double salary;
    private int experience;
    private int age;
    private String email;

    protected Employee(String fullName, Position position, double salary,
                    int experience, int age, String email) {
        this(UUID.randomUUID(), fullName, position, salary, experience, age, email);
    }

    protected Employee(Employee other) {
        this(requireNotNull(other).uuid, other.fullName, other.position, other.salary,
                other.experience, other.age, other.email);
    }

    private Employee(UUID uuid, String fullName, Position position, double salary,
                     int experience, int age, String email) {
        this.uuid = uuid;
        setFullName(fullName);
        setPosition(position);
        setSalary(salary);
        setExperience(experience);
        setAge(age);
        setEmail(email);
    }

    private static Employee requireNotNull(Employee other) {
        if (other == null) {
            throw new InvalidFieldValueException(
                    "Не можна скопіювати порожнього працівника");
        }
        return other;
    }

    @Override
    public UUID getUuid() {
        return uuid;
    }

    public String getShortInfo() {
        return getClass().getSimpleName() + ": " + fullName + " | UUID: " + uuid;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = checkText(fullName, "ПІБ");
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        if (position == null) {
            throw new InvalidFieldValueException("Посаду не вказано");
        }
        this.position = position;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        if (!Double.isFinite(salary) || salary < 0) {
            throw new InvalidFieldValueException("Зарплата не може бути від'ємною");
        }
        this.salary = salary;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        if (experience < 0 || experience > MAX_EXPERIENCE) {
            throw new InvalidFieldValueException(
                    "Стаж має бути від 0 до " + MAX_EXPERIENCE + " років");
        }
        this.experience = experience;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new InvalidFieldValueException(
                    "Вік має бути від " + MIN_AGE + " до " + MAX_AGE);
        }
        this.age = age;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidFieldValueException("Email не може бути порожнім");
        }

        String value = email.trim();
        int atIndex = value.indexOf('@');
        int dotIndex = value.lastIndexOf('.');

        if (value.contains(" ") || atIndex <= 0
                || atIndex != value.lastIndexOf('@')
                || dotIndex < atIndex + 2
                || dotIndex == value.length() - 1) {
            throw new InvalidFieldValueException(
                    "Некоректний email (приклад: name@gmail.com)");
        }
        this.email = value;
    }

    private static String checkText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidFieldValueException(
                    "Поле \"" + fieldName + "\" не може бути порожнім");
        }
        if (value.trim().length() > MAX_TEXT_LENGTH) {
            throw new InvalidFieldValueException("Поле \"" + fieldName
                    + "\" не може бути довшим за " + MAX_TEXT_LENGTH + " символів");
        }
        return value.trim();
    }

    public String getTypeName() {
        return "Працівник";
    }

    public double calculateAnnualIncome() {
        return salary * 12;
    }

    public abstract Employee copy();

    public String toFileString() {
        return getClass().getSimpleName() + ";" + clean(fullName) + ";"
                + position.name() + ";" + salary + ";" + experience + ";"
                + age + ";" + clean(email);
    }

    protected static String clean(String value) {
        return value.replace(';', ',');
    }

    @Override
    public String toString() {
        return "Employee{fullName='" + fullName
                + "', position='" + position.getTitle()
                + "', salary=" + salary
                + ", experience=" + experience
                + ", age=" + age
                + ", email='" + email
                + "', uuid=" + uuid + "}";
    }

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

    @Override
    public int hashCode() {
        return Objects.hash(fullName, position, salary, experience, age, email);
    }

    @Override
    public int compareTo(Employee other) {
        if (other == null) {
            throw new InvalidFieldValueException("Не можна порівняти з null");
        }

        int result = NAME_COLLATOR.compare(fullName, other.fullName);
        if (result != 0) {
            return result;
        }

        result = getClass().getSimpleName().compareTo(other.getClass().getSimpleName());
        if (result != 0) {
            return result;
        }

        result = email.compareToIgnoreCase(other.email);
        if (result != 0) {
            return result;
        }

        return Integer.compare(age, other.age);
    }

    private static Collator createCollator() {
        Collator collator = Collator.getInstance(Locale.forLanguageTag("uk-UA"));
        collator.setStrength(Collator.SECONDARY);
        return collator;
    }
}