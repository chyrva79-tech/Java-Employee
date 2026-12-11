import java.util.ArrayList;
import java.util.Scanner;

/**
 * Драйвер програми для роботи з працівниками
 * Реалізує консольне меню: створення, виведення, копіювання працівника
 * Усі працівники зберігаються в одному списку ArrayList
 */
public class Main {
    private static final int TYPE_BASE = 1;
    private static final int TYPE_CONTRACT = 2;
    private static final int TYPE_FULL_TIME = 3;

    /**
     * Точка входу в програму
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Employee> employees = new ArrayList<>();

        printHeader();

        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    createEmployee(scanner, employees, TYPE_BASE);
                    break;
                case "2":
                    createEmployee(scanner, employees, TYPE_CONTRACT);
                    break;
                case "3":
                    createEmployee(scanner, employees, TYPE_FULL_TIME);
                    break;
                case "4":
                    printAll(employees);
                    break;
                case "5":
                    copyEmployee(scanner, employees);
                    break;
                case "6":
                    System.out.println("Роботу завершено");
                    scanner.close();
                    return;
                default:
                    System.out.println("Помилка! Виберіть пункт від 1 до 6");
            }
        }
    }

    /**
     * Виводить інформаційну шапку програми
     */
    private static void printHeader() {
        System.out.println("==============================================");
        System.out.println(" Практична робота №7");
        System.out.println(" Наслідування, поліморфізм, колекції ArrayList");
        System.out.println(" Варіант 4: клас Employee");
        System.out.println(" Виконав: ПІБ, група");
        System.out.println("==============================================");
    }

    /**
     * Виводить головне меню
     */
    private static void printMenu() {
        System.out.println("\n МЕНЮ ПРОГРАМИ");
        System.out.println("1. Створити працівника (Employee)");
        System.out.println("2. Створити працівника за контрактом (ContractEmployee)");
        System.out.println("3. Створити штатного працівника (FullTimeEmployee)");
        System.out.println("4. Вивести інформацію про всіх працівників");
        System.out.println("5. Скопіювати працівника");
        System.out.println("6. Завершити роботу");
        System.out.print("Виберіть дію: ");
    }

    /**
     * Зчитує дані працівника обраного типу та додає його до списку
     * Об'єкти всіх типів зберігаються в одному ArrayList базового типу
     * Якщо конструктор кидає виняток, працівник не додається,
     * а програма продовжує роботу
     *
     * @param scanner сканер для введення
     * @param employees список працівників
     * @param type тип: TYPE_BASE, TYPE_CONTRACT або TYPE_FULL_TIME
     */
    private static void createEmployee(Scanner scanner, ArrayList<Employee> employees,
                                       int type) {
        String fullName = readText(scanner, "ПІБ: ");
        Position position = readPosition(scanner);
        double salary = readDouble(scanner, "Зарплата: ");
        int experience = readInt(scanner, "Стаж (років): ");
        int age = readInt(scanner, "Вік: ");
        String email = readText(scanner, "Email: ");

        try {
            Employee employee;

            if (type == TYPE_CONTRACT) {
                int contractMonths = readInt(scanner, "Строк контракту (місяців): ");
                String company = readText(scanner, "Компанія-замовник: ");
                employee = new ContractEmployee(fullName, position, salary,
                        experience, age, email, contractMonths, company);
            } else if (type == TYPE_FULL_TIME) {
                int vacationDays = readInt(scanner, "Днів відпустки на рік: ");
                double annualBonus = readDouble(scanner, "Річна премія: ");
                employee = new FullTimeEmployee(fullName, position, salary,
                        experience, age, email, vacationDays, annualBonus);
            } else {
                employee = new Employee(fullName, position, salary,
                        experience, age, email);
            }

            employees.add(employee);
            System.out.println("Створено: " + employee.getTypeName());
            System.out.println(employee);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка! " + e.getMessage());
            System.out.println("Працівника не створено");
        }
    }

    /**
     * Створює копію обраного працівника та додає її до списку
     * Метод copy() перевизначений у похідних класах,
     * тому копія має той самий тип, що й оригінал
     *
     * @param scanner сканер для введення
     * @param employees список працівників
     */
    private static void copyEmployee(Scanner scanner, ArrayList<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("Список працівників порожній, копіювати нікого");
            return;
        }

        printAll(employees);
        int number = readInt(scanner, "Номер працівника для копіювання: ");

        if (number < 1 || number > employees.size()) {
            System.out.println("Помилка! Немає працівника з номером " + number);
            return;
        }

        try {
            Employee original = employees.get(number - 1);
            Employee copy = original.copy();
            employees.add(copy);

            System.out.println("Створено копію: " + copy.getTypeName());
            System.out.println(copy);
            System.out.println("Копія дорівнює оригіналу (equals): "
                    + copy.equals(original));
            System.out.println("Це той самий об'єкт (==): " + (copy == original));
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка! " + e.getMessage());
        }
    }

    /**
     * Виводить інформацію про всіх працівників зі списку
     * Поліморфізм: кожен об'єкт обробляється через посилання Employee,
     * але викликаються перевизначені методи його власного класу
     * (getTypeName, toString, calculateAnnualIncome)
     *
     * @param employees список працівників
     */
    private static void printAll(ArrayList<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("Список працівників порожній");
            return;
        }

        System.out.println("\nПрацівників у списку: " + employees.size());
        int index = 1;
        double totalIncome = 0;

        for (Employee employee : employees) {
            double income = employee.calculateAnnualIncome();
            totalIncome += income;

            System.out.println(index++ + ". " + employee.getTypeName());
            System.out.println("   " + employee);
            System.out.println("   Річний дохід: " + income);
        }
        System.out.println("Сумарний річний дохід усіх працівників: " + totalIncome);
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