import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class FileManager {
    private static final String SEPARATOR = ";";
    private static final int BASE_FIELDS = 7;
    private static final int CHILD_FIELDS = 9;
    private static final int GRANDCHILD_FIELDS = 11;
    private static final String COMPANY_TYPE = "Company";
    private static final int COMPANY_FIELDS = 3;
    private static final String DEFAULT_COMPANY_NAME = "Компанія";
    private static final String DEFAULT_COMPANY_ADDRESS = "Адресу не вказано";

    public static Company loadCompany(String fileName) {
        File file = new File(fileName);

        if (!file.exists()) {
            System.out.println("Файл " + fileName + " не знайдено. "
                    + "Створено компанію за замовчуванням без працівників");
            return new Company(DEFAULT_COMPANY_NAME, DEFAULT_COMPANY_ADDRESS);
        }

        Company company = null;

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                if (company == null) {
                    company = readCompanyHeader(line, lineNumber);
                    if (line.trim().startsWith(COMPANY_TYPE + SEPARATOR)) {
                        continue;
                    }
                }

                try {
                    addEmployeeLine(company, line);
                } catch (IllegalArgumentException e) {
                    System.out.println("Рядок " + lineNumber
                            + " пропущено: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Помилка читання файлу: " + e.getMessage());
        }

        if (company == null) {
            System.out.println("У файлі немає даних компанії. "
                    + "Створено компанію за замовчуванням");
            company = new Company(DEFAULT_COMPANY_NAME, DEFAULT_COMPANY_ADDRESS);
        }
        return company;
    }

    public static boolean saveCompany(Company company, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(fileName, StandardCharsets.UTF_8))) {
            writer.write(company.toFileString());
            writer.newLine();

            for (Employee employee : company.getEmployees()) {
                writer.write(employee.toFileString() + SEPARATOR
                        + company.getQuantity(employee));
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Помилка запису файлу: " + e.getMessage());
            return false;
        }
    }

    private static Company readCompanyHeader(String line, int lineNumber) {
        String[] parts = line.split(SEPARATOR, -1);

        if (parts.length == COMPANY_FIELDS && parts[0].trim().equals(COMPANY_TYPE)) {
            try {
                return new Company(parts[1], parts[2]);
            } catch (IllegalArgumentException e) {
                System.out.println("Рядок " + lineNumber + ": " + e.getMessage());
            }
        } else {
            System.out.println("Рядок " + lineNumber + ": очікуються дані компанії "
                    + "у форматі Company;назва;адреса");
        }
        System.out.println("Створено компанію за замовчуванням");
        return new Company(DEFAULT_COMPANY_NAME, DEFAULT_COMPANY_ADDRESS);
    }

    private static void addEmployeeLine(Company company, String line) {
        int separatorIndex = line.lastIndexOf(SEPARATOR);

        if (separatorIndex < 0) {
            throw new IllegalArgumentException("немає поля кількості");
        }

        int quantity = parseInt(line.substring(separatorIndex + 1).trim(), "кількість");
        Employee employee = parseLine(line.substring(0, separatorIndex));
        company.addNewEmployee(employee, quantity);
    }

    public static Employee parseLine(String line) {
        String[] parts = line.split(SEPARATOR, -1);

        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }

        String type = parts[0];
        int expected;

        switch (type) {
            case "Employee":
            case "RegularEmployee":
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
            case "RegularEmployee":
                return new RegularEmployee(fullName, position, salary, experience, age, email);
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

    private static Position parsePosition(String value) {
        for (Position position : Position.values()) {
            if (position.name().equalsIgnoreCase(value)) {
                return position;
            }
        }
        throw new IllegalArgumentException("невідома посада '" + value + "'");
    }

    private static int parseInt(String value, String fieldName) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("некоректне значення поля \""
                    + fieldName + "\": '" + value + "'");
        }
    }

    private static double parseDouble(String value, String fieldName) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("некоректне значення поля \""
                    + fieldName + "\": '" + value + "'");
        }
    }
}