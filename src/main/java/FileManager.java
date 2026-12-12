import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Клас для читання та запису працівників у текстовий файл
 * Кожен об'єкт зберігається в окремому рядку, поля розділені ';'
 * Перше поле визначає клас об'єкта:
 * Employee, ContractEmployee, FullTimeEmployee, Intern, Manager
 */
public class FileManager {
    private static final String SEPARATOR = ";";
    private static final int BASE_FIELDS = 7;
    private static final int CHILD_FIELDS = 9;
    private static final int GRANDCHILD_FIELDS = 11;

    /**
     * Зчитує працівників з файлу
     * Некоректні рядки пропускаються з повідомленням,
     * порожні рядки ігноруються
     *
     * @param fileName ім'я файлу
     * @return список зчитаних працівників (порожній, якщо файлу немає)
     */
    public static ArrayList<Employee> load(String fileName) {
        ArrayList<Employee> employees = new ArrayList<>();
        File file = new File(fileName);

        if (!file.exists()) {
            System.out.println("Файл " + fileName
                    + " не знайдено. Починаємо з порожнього списку");
            return employees;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    employees.add(parseLine(line));
                } catch (IllegalArgumentException e) {
                    System.out.println("Рядок " + lineNumber
                            + " пропущено: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Помилка читання файлу: " + e.getMessage());
        }

        return employees;
    }

    /**
     * Записує всіх працівників у файл (старий вміст замінюється)
     *
     * @param employees список працівників
     * @param fileName ім'я файлу
     * @return true, якщо запис пройшов успішно
     */
    public static boolean save(ArrayList<Employee> employees, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(fileName, StandardCharsets.UTF_8))) {
            for (Employee employee : employees) {
                // поліморфізм: кожен клас формує свій рядок
                writer.write(employee.toFileString());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Помилка запису файлу: " + e.getMessage());
            return false;
        }
    }

    /**
     * Створює об'єкт потрібного класу з одного рядка файлу
     *
     * @param line рядок файлу
     * @return створений працівник
     * @throws IllegalArgumentException якщо рядок некоректний
     */
    public static Employee parseLine(String line) {
        String[] parts = line.split(SEPARATOR, -1);

        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }

        String type = parts[0];
        int expected;

        switch (type) {
            case "Employee":
                expected = BASE_FIELDS;
                break;
            case "ContractEmployee":
            case "FullTimeEmployee":
                expected = CHILD_FIELDS;
                break;
            case "Intern":
            case "Manager":
                expected = GRANDCHILD_FIELDS;
                break;
            default:
                throw new IllegalArgumentException(
                        "невідомий тип '" + type + "'");
        }

        if (parts.length != expected) {
            throw new IllegalArgumentException("для типу " + type
                    + " очікується " + expected + " полів, а є " + parts.length);
        }

        String fullName = parts[1];
        Position position = parsePosition(parts[2]);
        double salary = parseDouble(parts[3], "зарплата");
        int experience = parseInt(parts[4], "стаж");
        int age = parseInt(parts[5], "вік");
        String email = parts[6];

        switch (type) {
            case "Employee":
                return new Employee(fullName, position, salary, experience, age, email);
            case "ContractEmployee":
                return new ContractEmployee(fullName, position, salary, experience,
                        age, email, parseInt(parts[7], "строк контракту"), parts[8]);
            case "FullTimeEmployee":
                return new FullTimeEmployee(fullName, position, salary, experience,
                        age, email, parseInt(parts[7], "днів відпустки"),
                        parseDouble(parts[8], "премія"));
            case "Intern":
                return new Intern(fullName, position, salary, experience,
                        age, email, parseInt(parts[7], "строк контракту"), parts[8],
                        parts[9], parseDouble(parts[10], "стипендія"));
            default:
                return new Manager(fullName, position, salary, experience,
                        age, email, parseInt(parts[7], "днів відпустки"),
                        parseDouble(parts[8], "премія"),
                        parseInt(parts[9], "кількість підлеглих"),
                        parseDouble(parts[10], "надбавка"));
        }
    }

    /**
     * Перетворює назву посади (наприклад, DEVELOPER) у значення переліку
     *
     * @param value текст з файлу
     * @return посада
     * @throws IllegalArgumentException якщо такої посади немає
     */
    private static Position parsePosition(String value) {
        for (Position position : Position.values()) {
            if (position.name().equalsIgnoreCase(value)) {
                return position;
            }
        }
        throw new IllegalArgumentException("невідома посада '" + value + "'");
    }

    /**
     * Перетворює текст у ціле число
     *
     * @param value текст з файлу
     * @param fieldName назва поля для повідомлення про помилку
     * @return число
     * @throws IllegalArgumentException якщо текст не є цілим числом
     */
    private static int parseInt(String value, String fieldName) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("некоректне значення поля \""
                    + fieldName + "\": '" + value + "'");
        }
    }

    /**
     * Перетворює текст у дробове число
     *
     * @param value текст з файлу
     * @param fieldName назва поля для повідомлення про помилку
     * @return число
     * @throws IllegalArgumentException якщо текст не є числом
     */
    private static double parseDouble(String value, String fieldName) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("некоректне значення поля \""
                    + fieldName + "\": '" + value + "'");
        }
    }
}