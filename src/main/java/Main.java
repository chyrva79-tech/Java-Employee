import java.util.ArrayList;
import java.util.Scanner;

/**
 * Драйвер програми для роботи з ієрархією працівників
 * Ієрархія: Employee -> ContractEmployee -> Intern,
 *           Employee -> FullTimeEmployee -> Manager
 * Працівники зберігаються в компанії (клас Company, агрегація)
 * Під час запуску компанія і працівники зчитуються з файлу input.txt,
 * під час завершення роботи - записуються назад у файл
 */
public class Main {
    private static final String FILE_NAME = "input.txt";
    private static final int TYPE_BASE = 1;
    private static final int TYPE_CONTRACT = 2;
    private static final int TYPE_FULL_TIME = 3;
    private static final int TYPE_INTERN = 4;
    private static final int TYPE_MANAGER = 5;
    private static final String[] CLASS_NAMES = {"Employee", "ContractEmployee",
            "FullTimeEmployee", "Intern", "Manager"};

    /**
     * Точка входу в програму
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        printHeader();

        Company company = FileManager.loadCompany(FILE_NAME);
        System.out.println("Компанія: " + company.getName() + " ("
                + company.getAddress() + "), працівників: "
                + company.getEmployeeCount() + ", ставок: "
                + company.getTotalQuantity());

        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    searchMenu(scanner, company);
                    break;
                case "2":
                    createEmployee(scanner, company);
                    break;
                case "3":
                    printAll(company);
                    break;
                case "4":
                    saveData(company);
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
        System.out.println(" Практична робота №11");
        System.out.println(" Колекції, агрегація, класи-обгортки");
        System.out.println(" Варіант 4: клас Employee");
        System.out.println(" Виконав: ПІБ, група");
        System.out.println("==============================================");
    }

    /**
     * Виводить головне меню
     */
    private static void printMenu() {
        System.out.println("\n МЕНЮ ПРОГРАМИ");
        System.out.println("1. Пошук об'єкта");
        System.out.println("2. Створити новий об'єкт");
        System.out.println("3. Вивести інформацію про всі об'єкти");
        System.out.println("4. Завершити роботу");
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
     * Створює об'єкт обраного типу та додає його до компанії
     * методом addNewEmployee: якщо такий працівник уже є,
     * збільшується його кількість ставок
     * Якщо дані некоректні, об'єкт не додається,
     * а програма продовжує роботу
     *
     * @param scanner сканер для введення
     * @param company компанія
     */
    private static void createEmployee(Scanner scanner, Company company) {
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
                employee = new RegularEmployee(fullName, position, salary,
                        experience, age, email);
            } else if (type == TYPE_CONTRACT || type == TYPE_INTERN) {
                int contractMonths = readInt(scanner, "Строк контракту (місяців): ");
                String customer = readText(scanner, "Компанія-замовник: ");

                if (type == TYPE_INTERN) {
                    String university = readText(scanner, "Університет: ");
                    double stipend = readDouble(scanner, "Стипендія на місяць: ");
                    employee = new Intern(fullName, position, salary, experience,
                            age, email, contractMonths, customer, university, stipend);
                } else {
                    employee = new ContractEmployee(fullName, position, salary,
                            experience, age, email, contractMonths, customer);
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

            int quantity = readInt(scanner, "Кількість ставок: ");

            if (company.addNewEmployee(employee, quantity)) {
                System.out.println("Додано: " + employee.getTypeName());
                System.out.println(employee);
            } else {
                System.out.println("Такий працівник уже є в компанії. "
                        + "Кількість ставок збільшено на " + quantity
                        + " (тепер " + company.getQuantity(employee) + ")");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка! " + e.getMessage());
            System.out.println("Об'єкт не створено");
        }
    }

    /**
     * Виводить інформацію про компанію та всіх її працівників
     * Поліморфізм: кожен об'єкт обробляється через посилання Employee,
     * але викликаються перевизначені методи його власного класу
     * (getTypeName, toString, calculateAnnualIncome)
     *
     * @param company компанія
     */
    private static void printAll(Company company) {
        System.out.println("\n" + company);

        if (company.getEmployeeCount() == 0) {
            System.out.println("У компанії немає працівників");
            return;
        }

        printList(company.getEmployees(), company);
    }

    /**
     * Виводить список працівників з нумерацією, типом, кількістю ставок
     * і річним доходом
     *
     * @param list список для виведення
     * @param company компанія, з якої береться кількість ставок
     */
    private static void printList(ArrayList<Employee> list, Company company) {
        int index = 1;
        for (Employee employee : list) {
            System.out.println(index++ + ". " + employee.getTypeName());
            System.out.println("   " + employee);
            System.out.println("   Кількість ставок: " + company.getQuantity(employee)
                    + ", річний дохід: " + employee.calculateAnnualIncome());
        }
    }

    /**
     * Підменю пошуку: вибір критерію або повернення до головного меню
     * Пошук виконують методи класу Company, колекція не змінюється
     *
     * @param scanner сканер для введення
     * @param company компанія
     */
    private static void searchMenu(Scanner scanner, Company company) {
        while (true) {
            System.out.println("\n ПОШУК ОБ'ЄКТА");
            System.out.println("1. За ПІБ (частина ПІБ)");
            System.out.println("2. За типом працівника");
            System.out.println("3. За посадою");
            System.out.println("4. За діапазоном зарплати");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Виберіть критерій: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    runSearchByName(scanner, company);
                    break;
                case "2":
                    runSearchByType(scanner, company);
                    break;
                case "3":
                    runSearchByPosition(scanner, company);
                    break;
                case "4":
                    runSearchBySalary(scanner, company);
                    break;
                case "0":
                    System.out.println("Повернення до головного меню");
                    return;
                default:
                    System.out.println("Помилка! Виберіть пункт від 0 до 4");
            }
        }
    }

    /**
     * Зчитує частину ПІБ та виконує пошук за ПІБ
     *
     * @param scanner сканер для введення
     * @param company компанія
     */
    private static void runSearchByName(Scanner scanner, Company company) {
        String text = readText(scanner, "Введіть ПІБ або його частину: ");
        printSearchResults(company.searchByName(text), company);
    }

    /**
     * Зчитує тип працівника та виконує пошук за типом
     *
     * @param scanner сканер для введення
     * @param company компанія
     */
    private static void runSearchByType(Scanner scanner, Company company) {
        System.out.println("Типи працівників:");
        for (int i = 0; i < CLASS_NAMES.length; i++) {
            System.out.println((i + 1) + ". " + CLASS_NAMES[i]);
        }

        while (true) {
            int number = readInt(scanner, "Виберіть тип: ");

            if (number >= 1 && number <= CLASS_NAMES.length) {
                printSearchResults(company.searchByType(CLASS_NAMES[number - 1]), company);
                return;
            }
            System.out.println("Помилка! Виберіть номер від 1 до " + CLASS_NAMES.length);
        }
    }

    /**
     * Зчитує посаду та виконує пошук за посадою
     *
     * @param scanner сканер для введення
     * @param company компанія
     */
    private static void runSearchByPosition(Scanner scanner, Company company) {
        Position position = readPosition(scanner);
        printSearchResults(company.searchByPosition(position), company);
    }

    /**
     * Зчитує межі зарплати та виконує пошук за діапазоном
     * Межі повинні бути невід'ємними, мінімум не більший за максимум
     *
     * @param scanner сканер для введення
     * @param company компанія
     */
    private static void runSearchBySalary(Scanner scanner, Company company) {
        double min = readDouble(scanner, "Мінімальна зарплата: ");
        double max = readDouble(scanner, "Максимальна зарплата: ");

        if (min < 0 || max < 0) {
            System.out.println("Помилка! Зарплата не може бути від'ємною");
            return;
        }
        if (min > max) {
            System.out.println("Помилка! Мінімальна зарплата більша за максимальну");
            return;
        }
        printSearchResults(company.searchBySalaryRange(min, max), company);
    }

    /**
     * Виводить результати пошуку або повідомлення, що нічого не знайдено
     *
     * @param results знайдені працівники
     * @param company компанія, з якої береться кількість ставок
     */
    private static void printSearchResults(ArrayList<Employee> results, Company company) {
        if (results.isEmpty()) {
            System.out.println("Жоден об'єкт не відповідає умовам пошуку");
            return;
        }

        System.out.println("Знайдено об'єктів: " + results.size());
        printList(results, company);
    }

    /**
     * Записує компанію та всіх її працівників у файл
     *
     * @param company компанія
     */
    private static void saveData(Company company) {
        if (FileManager.saveCompany(company, FILE_NAME)) {
            System.out.println("Дані збережено у файл " + FILE_NAME
                    + " (" + company.getEmployeeCount() + " працівників)");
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