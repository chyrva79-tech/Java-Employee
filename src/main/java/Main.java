import java.util.ArrayList;
import java.util.Scanner;

/**
 * Драйвер програми для роботи з працівниками
 * Створює список працівників, кількість яких вводить користувач,
 * та виводить інформацію про кожного
 */
public class Main {

    /**
     * Точка входу в програму
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Employee> employees = new ArrayList<>();

        int count = readInt(scanner, "Введіть кількість працівників: ", 1);

        for (int i = 1; i <= count; i++) {
            System.out.println("\nПрацівник №" + i);

            String fullName = readText(scanner, "ПІБ: ");
            String position = readText(scanner, "Посада: ");
            double salary = readDouble(scanner, "Зарплата: ", 0);
            int experience = readInt(scanner, "Стаж (років): ", 0);
            int age = readInt(scanner, "Вік: ", 0);
            String email = readText(scanner, "Email: ");

            employees.add(new Employee(fullName, position, salary,
                    experience, age, email));
        }

        System.out.println("\nСписок працівників (" + employees.size() + "):");
        for (Employee employee : employees) {
            System.out.println(employee);
        }

        scanner.close();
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
     * Зчитує ціле число, не менше за min; повторює запит при помилці
     *
     * @param scanner сканер для введення
     * @param prompt текст запиту
     * @param min мінімально допустиме значення
     * @return введене число
     */
    private static int readInt(Scanner scanner, String prompt, int min) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();

            try {
                int number = Integer.parseInt(value);

                if (number >= min) {
                    return number;
                }
                System.out.println("Помилка! Число має бути не менше " + min);
            } catch (NumberFormatException e) {
                System.out.println("Помилка! Введіть ціле число");
            }
        }
    }

    /**
     * Зчитує дробове число, не менше за min; кома теж допускається
     * Повторює запит при помилці
     *
     * @param scanner сканер для введення
     * @param prompt текст запиту
     * @param min мінімально допустиме значення
     * @return введене число
     */
    private static double readDouble(Scanner scanner, String prompt, double min) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim().replace(',', '.');

            try {
                double number = Double.parseDouble(value);

                if (Double.isFinite(number) && number >= min) {
                    return number;
                }
                System.out.println("Помилка! Число має бути не менше " + min);
            } catch (NumberFormatException e) {
                System.out.println("Помилка! Введіть число");
            }
        }
    }
}