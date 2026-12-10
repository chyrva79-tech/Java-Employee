import java.util.ArrayList;
import java.util.Scanner;

/**
 * Драйвер програми для роботи з працівниками
 * Реалізує консольне меню: створення працівника, виведення списку, вихід
 */
public class Main {

    /**
     * Точка входу в програму
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Employee> employees = new ArrayList<>();

        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    createEmployee(scanner, employees);
                    break;
                case "2":
                    printAll(employees);
                    break;
                case "3":
                    System.out.println("Роботу завершено");
                    scanner.close();
                    return;
                default:
                    System.out.println("Помилка! Виберіть пункт від 1 до 3");
            }
        }
    }

    /**
     * Виводить головне меню
     */
    private static void printMenu() {
        System.out.println("\n МЕНЮ ПРОГРАМИ");
        System.out.println("1. Створити нового працівника");
        System.out.println("2. Вивести інформацію про всіх працівників");
        System.out.println("3. Завершити роботу");
        System.out.print("Виберіть дію: ");
    }

    /**
     * Зчитує дані працівника та додає його до списку
     * Якщо конструктор кидає виняток, працівник не додається,
     * а програма продовжує роботу
     *
     * @param scanner сканер для введення
     * @param employees список працівників
     */
    private static void createEmployee(Scanner scanner,
                                       ArrayList<Employee> employees) {
        String fullName = readText(scanner, "ПІБ: ");
        Position position = readPosition(scanner);
        double salary = readDouble(scanner, "Зарплата: ");
        int experience = readInt(scanner, "Стаж (років): ");
        int age = readInt(scanner, "Вік: ");
        String email = readText(scanner, "Email: ");

        try {
            Employee employee = new Employee(fullName, position, salary,
                    experience, age, email);
            employees.add(employee);
            System.out.println("Працівника успішно створено:");
            System.out.println(employee);
            System.out.println("Усього створено об'єктів Employee: "
                    + Employee.getCreatedCount());
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка! " + e.getMessage());
            System.out.println("Працівника не створено");
        }
    }

    /**
     * Виводить інформацію про всіх працівників
     *
     * @param employees список працівників
     */
    private static void printAll(ArrayList<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("Список працівників порожній");
            return;
        }

        System.out.println("\nСписок працівників (" + employees.size() + "):");
        System.out.println("Усього створено об'єктів Employee: "
                + Employee.getCreatedCount());
        int index = 1;
        for (Employee employee : employees) {
            System.out.println(index++ + ". " + employee);
        }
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