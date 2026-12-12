import java.util.ArrayList;
import java.util.Scanner;

/**
 * Драйвер програми для роботи з ієрархією працівників
 * Ієрархія: Employee -> ContractEmployee -> Intern,
 *           Employee -> FullTimeEmployee -> Manager
 * Усі об'єкти зберігаються в одній колекції ArrayList
 * Під час запуску дані зчитуються з файлу input.txt,
 * під час завершення роботи - записуються назад у файл
 */
public class Main {
    private static final String FILE_NAME = "input.txt";
    private static final int TYPE_BASE = 1;
    private static final int TYPE_CONTRACT = 2;
    private static final int TYPE_FULL_TIME = 3;
    private static final int TYPE_INTERN = 4;
    private static final int TYPE_MANAGER = 5;

    /**
     * Точка входу в програму
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        printHeader();

        ArrayList<Employee> employees = FileManager.load(FILE_NAME);
        System.out.println("Зчитано з файлу " + FILE_NAME + ": "
                + employees.size() + " об'єктів");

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
                    saveData(employees);
                    System.out.println("Роботу завершено");
                    scanner.close();
                    return;
                default:
                    System.out.println("Помилка! Виберіть пункт від 1 до 3");
            }
        }
    }

    /**
     * Виводить інформаційну шапку програми
     */
    private static void printHeader() {
        System.out.println("==============================================");
        System.out.println(" Практична робота №9");
        System.out.println(" Ієрархія успадкування, робота з файлами");
        System.out.println(" Варіант 4: клас Employee");
        System.out.println(" Виконав: ПІБ, група");
        System.out.println("==============================================");
    }

    /**
     * Виводить головне меню
     */
    private static void printMenu() {
        System.out.println("\n МЕНЮ ПРОГРАМИ");
        System.out.println("1. Створити новий об'єкт");
        System.out.println("2. Вивести інформацію про всі об'єкти");
        System.out.println("3. Завершити роботу");
        System.out.print("Виберіть дію: ");
    }

    /**
     * Виводить список типів і зчитує вибір користувача
     * Повторює запит, поки номер некоректний
     *
     * @param scanner сканер для введення
     * @return номер типу від TYPE_BASE до TYPE_MANAGER або 0 для повернення до меню
     */
    private static int readType(Scanner scanner) {
        System.out.println("\n ТИП НОВОГО ОБ'ЄКТА");
        System.out.println("1. Працівник (Employee)");
        System.out.println("2. Працівник за контрактом (ContractEmployee)");
        System.out.println("3. Штатний працівник (FullTimeEmployee)");
        System.out.println("4. Стажер (Intern)");
        System.out.println("5. Керівник команди (Manager)");
        System.out.println("0. Повернутися до головного меню");

        while (true) {
            int type = readInt(scanner, "Виберіть тип: ");

            if (type == 0 || (type >= TYPE_BASE && type <= TYPE_MANAGER)) {
                return type;
            }
            System.out.println("Помилка! Виберіть номер від 0 до " + TYPE_MANAGER);
        }
    }

    /**
     * Створює об'єкт обраного типу та додає його до спільного списку
     * Об'єкти всіх типів зберігаються в одному ArrayList базового типу
     * Якщо конструктор кидає виняток, об'єкт не додається,
     * а програма продовжує роботу
     *
     * @param scanner сканер для введення
     * @param employees список працівників
     */
    private static void createEmployee(Scanner scanner, ArrayList<Employee> employees) {
        int type = readType(scanner);

        if (type == 0) {
            System.out.println("Повернення до головного меню");
            return;
        }

        String fullName = readText(scanner, "ПІБ: ");
        Position position = readPosition(scanner);
        double salary = readDouble(scanner, "Зарплата: ");
        int experience = readInt(scanner, "Стаж (років): ");
        int age = readInt(scanner, "Вік: ");
        String email = readText(scanner, "Email: ");

        try {
            Employee employee;

            if (type == TYPE_BASE) {
                employee = new Employee(fullName, position, salary,
                        experience, age, email);
            } else if (type == TYPE_CONTRACT || type == TYPE_INTERN) {
                int contractMonths = readInt(scanner, "Строк контракту (місяців): ");
                String company = readText(scanner, "Компанія-замовник: ");

                if (type == TYPE_INTERN) {
                    String university = readText(scanner, "Університет: ");
                    double stipend = readDouble(scanner, "Стипендія на місяць: ");
                    employee = new Intern(fullName, position, salary, experience,
                            age, email, contractMonths, company, university, stipend);
                } else {
                    employee = new ContractEmployee(fullName, position, salary,
                            experience, age, email, contractMonths, company);
                }
            } else {
                int vacationDays = readInt(scanner, "Днів відпустки на рік: ");
                double annualBonus = readDouble(scanner, "Річна премія: ");

                if (type == TYPE_MANAGER) {
                    int teamSize = readInt(scanner, "Кількість підлеглих: ");
                    double bonusPerMember = readDouble(scanner,
                            "Надбавка за підлеглого на місяць: ");
                    employee = new Manager(fullName, position, salary, experience,
                            age, email, vacationDays, annualBonus,
                            teamSize, bonusPerMember);
                } else {
                    employee = new FullTimeEmployee(fullName, position, salary,
                            experience, age, email, vacationDays, annualBonus);
                }
            }

            employees.add(employee);
            System.out.println("Створено: " + employee.getTypeName());
            System.out.println(employee);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка! " + e.getMessage());
            System.out.println("Об'єкт не створено");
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
     * Шукає працівників, ПІБ яких містить заданий текст (без урахування регістру)
     * Колекція не змінюється, результат - новий список
     *
     * @param employees список працівників
     * @param text частина ПІБ
     * @return новий список знайдених працівників
     */
    static ArrayList<Employee> searchByName(ArrayList<Employee> employees, String text) {
        ArrayList<Employee> result = new ArrayList<>();
        String lowerText = text.trim().toLowerCase();

        for (Employee employee : employees) {
            if (employee.getFullName().toLowerCase().contains(lowerText)) {
                result.add(employee);
            }
        }
        return result;
    }

    /**
     * Шукає працівників заданого класу (Employee, ContractEmployee,
     * FullTimeEmployee, Intern, Manager)
     * Порівнюється точний клас об'єкта, тому нащадки окремого класу не потрапляють
     *
     * @param employees список працівників
     * @param className назва класу
     * @return новий список знайдених працівників
     */
    static ArrayList<Employee> searchByType(ArrayList<Employee> employees, String className) {
        ArrayList<Employee> result = new ArrayList<>();

        for (Employee employee : employees) {
            if (employee.getClass().getSimpleName().equals(className)) {
                result.add(employee);
            }
        }
        return result;
    }

    /**
     * Шукає працівників із заданою посадою
     *
     * @param employees список працівників
     * @param position посада
     * @return новий список знайдених працівників
     */
    static ArrayList<Employee> searchByPosition(ArrayList<Employee> employees,
                                                Position position) {
        ArrayList<Employee> result = new ArrayList<>();

        for (Employee employee : employees) {
            if (employee.getPosition() == position) {
                result.add(employee);
            }
        }
        return result;
    }

    /**
     * Шукає працівників із зарплатою в межах [min; max] включно
     *
     * @param employees список працівників
     * @param min мінімальна зарплата
     * @param max максимальна зарплата
     * @return новий список знайдених працівників
     */
    static ArrayList<Employee> searchBySalaryRange(ArrayList<Employee> employees,
                                                   double min, double max) {
        ArrayList<Employee> result = new ArrayList<>();

        for (Employee employee : employees) {
            if (employee.getSalary() >= min && employee.getSalary() <= max) {
                result.add(employee);
            }
        }
        return result;
    }

    /**
     * Записує всіх працівників зі списку у файл
     *
     * @param employees список працівників
     */
    private static void saveData(ArrayList<Employee> employees) {
        if (FileManager.save(employees, FILE_NAME)) {
            System.out.println("Дані збережено у файл " + FILE_NAME
                    + " (" + employees.size() + " об'єктів)");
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