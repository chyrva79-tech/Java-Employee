import java.util.ArrayList;
import java.util.Scanner;

/**
 * Драйвер програми для роботи з працівниками відділу
 * Реалізує консольне меню: створення, виведення, копіювання працівника
 */
public class Main {
    private static final String DEPARTMENT_NAME = "IT-відділ";

    /**
     * Точка входу в програму
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Department department = new Department(DEPARTMENT_NAME);

        printHeader();

        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    createEmployee(scanner, department);
                    break;
                case "2":
                    printAll(department);
                    break;
                case "3":
                    copyEmployee(scanner, department);
                    break;
                case "4":
                    System.out.println("Роботу завершено");
                    scanner.close();
                    return;
                default:
                    System.out.println("Помилка! Виберіть пункт від 1 до 4");
            }
        }
    }

    /**
     * Виводить інформаційну шапку програми
     */
    private static void printHeader() {
        System.out.println("==============================================");
        System.out.println(" Практична робота №6");
        System.out.println(" Статичні члени, агрегація, перерахування");
        System.out.println(" Варіант 4: клас Employee, відділ Department");
        System.out.println(" Виконав: ПІБ, група");
        System.out.println("==============================================");
    }

    /**
     * Виводить головне меню
     */
    private static void printMenu() {
        System.out.println("\n МЕНЮ ПРОГРАМИ");
        System.out.println("1. Створити нового працівника");
        System.out.println("2. Вивести інформацію про всіх працівників");
        System.out.println("3. Скопіювати працівника");
        System.out.println("4. Завершити роботу");
        System.out.print("Виберіть дію: ");
    }

    /**
     * Зчитує дані працівника та додає його до відділу
     * Якщо конструктор кидає виняток, працівник не додається,
     * а програма продовжує роботу
     *
     * @param scanner сканер для введення
     * @param department відділ
     */
    private static void createEmployee(Scanner scanner, Department department) {
        String fullName = readText(scanner, "ПІБ: ");
        Position position = readPosition(scanner);
        double salary = readDouble(scanner, "Зарплата: ");
        int experience = readInt(scanner, "Стаж (років): ");
        int age = readInt(scanner, "Вік: ");
        String email = readText(scanner, "Email: ");

        try {
            Employee employee = new Employee(fullName, position, salary,
                    experience, age, email);
            department.addEmployee(employee);
            System.out.println("Працівника успішно створено:");
            System.out.println(employee);
            printCreatedCount();
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка! " + e.getMessage());
            System.out.println("Працівника не створено");
        }
    }

    /**
     * Створює копію обраного працівника конструктором копіювання
     * та додає її до відділу
     *
     * @param scanner сканер для введення
     * @param department відділ
     */
    private static void copyEmployee(Scanner scanner, Department department) {
        if (department.getEmployeeCount() == 0) {
            System.out.println("Список працівників порожній, копіювати нікого");
            return;
        }

        printAll(department);
        int number = readInt(scanner, "Номер працівника для копіювання: ");

        try {
            Employee original = department.getEmployee(number);
            Employee copy = new Employee(original);
            department.addEmployee(copy);

            System.out.println("Копію створено:");
            System.out.println(copy);
            System.out.println("Копія дорівнює оригіналу (equals): "
                    + copy.equals(original));
            System.out.println("Це той самий об'єкт (==): " + (copy == original));
            printCreatedCount();
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка! " + e.getMessage());
        }
    }

    /**
     * Виводить інформацію про відділ та всіх його працівників
     *
     * @param department відділ
     */
    private static void printAll(Department department) {
        System.out.println("\n" + department);

        if (department.getEmployeeCount() == 0) {
            System.out.println("Список працівників порожній");
            return;
        }

        ArrayList<Employee> employees = department.getEmployees();
        int index = 1;
        for (Employee employee : employees) {
            System.out.println(index++ + ". " + employee);
        }
        printCreatedCount();
    }

    /**
     * Виводить значення статичного лічильника створених об'єктів
     */
    private static void printCreatedCount() {
        System.out.println("Усього створено об'єктів Employee: "
                + Employee.getCreatedCount());
    }

    /**
     * Виводить список посад і зчитує номер обраної
     * Повторює запит, поки номер некоректний
     *
     * @param scanner сканер для введення
     * @return обрана посада
     */
    private static Position readPosition(Scanner scanner) {
        Position[] positions = Position.values();

        System.out.println("Посади:");
        for (int i = 0; i < positions.length; i++) {
            System.out.println((i + 1) + ". " + positions[i].getTitle());
        }

        while (true) {
            int number = readInt(scanner, "Виберіть посаду: ");

            if (number >= 1 && number <= positions.length) {
                return positions[number - 1];
            }
            System.out.println("Помилка! Виберіть номер від 1 до "
                    + positions.length);
        }
    }

    /**
     * Зчитує непорожній текст; повторює запит, поки рядок порожній
     *
     * @param scanner сканер для введення
     * @param prompt текст запиту
     * @return введений текст без зайвих пробілів
     */
    private static String readText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Помилка! Поле не може бути порожнім");
        }
    }

    /**
     * Зчитує ціле число; повторює запит при нечисловому введенні
     *
     * @param scanner сканер для введення
     * @param prompt текст запиту
     * @return введене число
     */
    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();

            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Помилка! Введіть ціле число");
            }
        }
    }

    /**
     * Зчитує дробове число (кома теж допускається);
     * повторює запит при нечисловому введенні
     *
     * @param scanner сканер для введення
     * @param prompt текст запиту
     * @return введене число
     */
    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim().replace(',', '.');

            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e) {
                System.out.println("Помилка! Введіть число");
            }
        }
    }
}
