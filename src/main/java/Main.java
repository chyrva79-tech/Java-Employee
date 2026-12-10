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

        System.out.print("Введіть кількість працівників: ");
        int count = Integer.parseInt(scanner.nextLine().trim());

        for (int i = 1; i <= count; i++) {
            System.out.println("\nПрацівник №" + i);

            System.out.print("ПІБ: ");
            String fullName = scanner.nextLine();

            System.out.print("Посада: ");
            String position = scanner.nextLine();

            System.out.print("Зарплата: ");
            double salary = Double.parseDouble(scanner.nextLine().trim());

            System.out.print("Стаж (років): ");
            int experience = Integer.parseInt(scanner.nextLine().trim());

            employees.add(new Employee(fullName, position, salary, experience));
        }

        System.out.println("\nСписок працівників:");
        for (Employee employee : employees) {
            System.out.println(employee);
        }

        scanner.close();
    }
}