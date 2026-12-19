import java.util.ArrayList;
import java.util.Comparator;
import java.util.Scanner;

public class Main {
    private static final String FILE_NAME = "input.txt";
    private static final int TYPE_BASE = 1;
    private static final int TYPE_CONTRACT = 2;
    private static final int TYPE_FULL_TIME = 3;
    private static final int TYPE_INTERN = 4;
    private static final int TYPE_MANAGER = 5;
    private static final String[] CLASS_NAMES = {"RegularEmployee", "ContractEmployee",
            "FullTimeEmployee", "Intern", "Manager"};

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
                    modifyEmployee(scanner, company);
                    break;
                case "4":
                    deleteEmployee(scanner, company);
                    break;
                case "5":
                    printAll(company);
                    break;
                case "6":
                    sortMenu(scanner, company);
                    break;
                case "7":
                    saveData(company);
                    System.out.println("Роботу завершено");
                    scanner.close();
                    return;
                default:
                    System.out.println("Помилка! Виберіть пункт від 1 до 7");
            }
        }
    }

    private static void printHeader() {
        System.out.println("==============================================");
        System.out.println(" Лабораторна робота №18");
        System.out.println(" Власні винятки та автотести для їх перевірки");
        System.out.println(" Варіант 4: клас Employee");
        System.out.println("==============================================");
    }

    private static void printMenu() {
        System.out.println("\n МЕНЮ ПРОГРАМИ");
        System.out.println("1. Пошук об'єкта");
        System.out.println("2. Створити новий об'єкт");
        System.out.println("3. Модифікувати об'єкт");
        System.out.println("4. Видалити об'єкт");
        System.out.println("5. Вивести інформацію про всі об'єкти");
        System.out.println("6. Вивести відсортовану інформацію про всі об'єкти");
        System.out.println("7. Завершити роботу");
        System.out.print("Виберіть дію: ");
    }

    private static int readType(Scanner scanner) {
        System.out.println("\n ТИП НОВОГО ОБ'ЄКТА");
        System.out.println("1. Працівник (RegularEmployee)");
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

    private static Employee chooseEmployee(Scanner scanner, Company company, String action) {
        if (company.getEmployeeCount() == 0) {
            System.out.println("У компанії немає працівників");
            return null;
        }

        ArrayList<Employee> employees = company.getEmployees();
        System.out.println("\nОберіть працівника для " + action + ":");
        for (int i = 0; i < employees.size(); i++) {
            System.out.println((i + 1) + ". " + employees.get(i).getShortInfo());
        }
        System.out.println("0. Повернутися до головного меню");

        while (true) {
            int number = readInt(scanner, "Номер працівника: ");

            if (number == 0) {
                System.out.println("Повернення до головного меню");
                return null;
            }
            if (number >= 1 && number <= employees.size()) {
                return employees.get(number - 1);
            }
            System.out.println("Помилка! Виберіть номер від 0 до " + employees.size());
        }
    }

    private static void modifyEmployee(Scanner scanner, Company company) {
        Employee original = chooseEmployee(scanner, company, "модифікації");

        if (original == null) {
            return;
        }

        System.out.println("\n АТРИБУТ ДЛЯ ЗМІНИ");
        System.out.println("1. ПІБ");
        System.out.println("2. Посада");
        System.out.println("3. Зарплата");
        System.out.println("4. Стаж");
        System.out.println("5. Вік");
        System.out.println("6. Email");
        System.out.println("0. Скасувати");

        int attribute;
        while (true) {
            attribute = readInt(scanner, "Виберіть атрибут: ");

            if (attribute >= 0 && attribute <= 6) {
                break;
            }
            System.out.println("Помилка! Виберіть номер від 0 до 6");
        }

        if (attribute == 0) {
            System.out.println("Модифікацію скасовано");
            return;
        }

        Employee changed = original.copy();

        try {
            switch (attribute) {
                case 1:
                    changed.setFullName(readText(scanner, "Нове ПІБ: "));
                    break;
                case 2:
                    changed.setPosition(readPosition(scanner));
                    break;
                case 3:
                    changed.setSalary(readDouble(scanner, "Нова зарплата: "));
                    break;
                case 4:
                    changed.setExperience(readInt(scanner, "Новий стаж (років): "));
                    break;
                case 5:
                    changed.setAge(readInt(scanner, "Новий вік: "));
                    break;
                default:
                    changed.setEmail(readText(scanner, "Новий email: "));
            }

            company.update(original, changed);
            System.out.println("Працівника оновлено:");
            System.out.println("   " + changed);
        } catch (InvalidFieldValueException e) {
            System.out.println("Помилка! " + e.getMessage() + ". Дані не змінено");
        } catch (ObjectNotFoundException e) {
            System.out.println("Помилка! " + e.getMessage());
        }
    }

    private static void deleteEmployee(Scanner scanner, Company company) {
        Employee employee = chooseEmployee(scanner, company, "видалення");

        if (employee == null) {
            return;
        }

        String answer = readText(scanner, "Видалити " + employee.getFullName()
                + "? (так/ні): ").toLowerCase();

        if (!answer.equals("так") && !answer.equals("т")
                && !answer.equals("yes") && !answer.equals("y")) {
            System.out.println("Видалення скасовано");
            return;
        }

        try {
            company.delete(employee);
            System.out.println("Працівника видалено. Залишилось працівників: "
                    + company.getEmployeeCount());
        } catch (ObjectNotFoundException e) {
            System.out.println("Помилка! " + e.getMessage());
        }
    }

    private static void printAll(Company company) {
        System.out.println("\n" + company);

        if (company.getEmployeeCount() == 0) {
            System.out.println("У компанії немає працівників");
            return;
        }

        printList(company.getEmployees(), company);
    }

    private static void sortMenu(Scanner scanner, Company company) {
        if (company.getEmployeeCount() == 0) {
            System.out.println("У компанії немає працівників");
            return;
        }

        while (true) {
            System.out.println("\n Оберіть критерій сортування:");
            System.out.println("1. Сортувати за ПІБ (А-Я)");
            System.out.println("2. Сортувати за зарплатою (за зростанням)");
            System.out.println("3. Сортувати за стажем (за спаданням)");
            System.out.println("4. Сортувати за типом працівника");
            System.out.println("0. Повернутися в головне меню");
            System.out.print("Виберіть критерій: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    printSorted(company, EmployeeComparators.byName(), "за ПІБ");
                    break;
                case "2":
                    printSorted(company, EmployeeComparators.bySalary(), "за зарплатою");
                    break;
                case "3":
                    printSorted(company, EmployeeComparators.byExperienceDesc(), "за стажем");
                    break;
                case "4":
                    printSorted(company, EmployeeComparators.byType(), "за типом");
                    break;
                case "0":
                    System.out.println("Повернення до головного меню");
                    return;
                default:
                    System.out.println("Помилка! Виберіть пункт від 0 до 4");
            }
        }
    }

    private static void printSorted(Company company, Comparator<Employee> comparator,
                                    String title) {
        System.out.println("\nПрацівники, відсортовані " + title + ":");
        printList(company.getSortedEmployees(comparator), company);
    }

    private static void printList(ArrayList<Employee> list, Company company) {
        int index = 1;
        for (Employee employee : list) {
            System.out.println(index++ + ". " + employee.getShortInfo());
            System.out.println("   " + employee);
            System.out.println("   Кількість ставок: " + company.getQuantity(employee)
                    + ", річний дохід: " + employee.calculateAnnualIncome());
        }
    }

    private static void searchMenu(Scanner scanner, Company company) {
        while (true) {
            System.out.println("\n ПОШУК ОБ'ЄКТА");
            System.out.println("1. За ПІБ (частина ПІБ)");
            System.out.println("2. За типом працівника");
            System.out.println("3. За посадою");
            System.out.println("4. За діапазоном зарплати");
            System.out.println("5. За UUID");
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
                case "5":
                    runSearchByUuid(scanner, company);
                    break;
                case "0":
                    System.out.println("Повернення до головного меню");
                    return;
                default:
                    System.out.println("Помилка! Виберіть пункт від 0 до 5");
            }
        }
    }

    private static void runSearchByName(Scanner scanner, Company company) {
        String text = readText(scanner, "Введіть ПІБ або його частину: ");
        printSearchResults(company.searchByName(text), company);
    }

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

    private static void runSearchByPosition(Scanner scanner, Company company) {
        Position position = readPosition(scanner);
        printSearchResults(company.searchByPosition(position), company);
    }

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

    private static void runSearchByUuid(Scanner scanner, Company company) {
        String text = readText(scanner, "Введіть UUID: ");

        try {
            Employee found = company.findByUuid(text);

            if (found == null) {
                System.out.println("Об'єкт з таким UUID не знайдено");
                return;
            }

            System.out.println("Знайдено: " + found.getTypeName());
            System.out.println("   " + found);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка! " + e.getMessage());
        }
    }

    private static void printSearchResults(ArrayList<Employee> results, Company company) {
        if (results.isEmpty()) {
            System.out.println("Жоден об'єкт не відповідає умовам пошуку");
            return;
        }

        System.out.println("Знайдено об'єктів: " + results.size());
        printList(results, company);
    }

    private static void saveData(Company company) {
        if (FileManager.saveCompany(company, FILE_NAME)) {
            System.out.println("Дані збережено у файл " + FILE_NAME
                    + " (" + company.getEmployeeCount() + " працівників)");
        }
    }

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