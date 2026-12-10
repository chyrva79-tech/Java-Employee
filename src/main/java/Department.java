import java.util.ArrayList;

/**
 * Клас відділу компанії (агрегація)
 * Відділ містить список працівників; працівники існують незалежно
 * від відділу і можуть бути створені до нього
 */
public class Department {
    private static final int MAX_NAME_LENGTH = 100;

    private String name;
    private ArrayList<Employee> employees;

    /**
     * Створює порожній відділ
     *
     * @param name назва відділу
     * @throws IllegalArgumentException якщо назва порожня або задовга
     */
    public Department(String name) {
        setName(name);
        employees = new ArrayList<>();
    }

    /**
     * Повертає назву відділу
     *
     * @return назва відділу
     */
    public String getName() {
        return name;
    }

    /**
     * Встановлює назву відділу
     *
     * @param name нова назва
     * @throws IllegalArgumentException якщо назва порожня або задовга
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва відділу не може бути порожньою");
        }
        if (name.trim().length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Назва відділу не може бути довшою за "
                    + MAX_NAME_LENGTH + " символів");
        }
        this.name = name.trim();
    }

    /**
     * Додає працівника до відділу
     *
     * @param employee працівник
     * @throws IllegalArgumentException якщо працівник дорівнює null
     */
    public void addEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Працівника не вказано");
        }
        employees.add(employee);
    }

    /**
     * Повертає працівника за порядковим номером (починаючи з 1)
     *
     * @param number номер працівника у списку
     * @return працівник
     * @throws IllegalArgumentException якщо номер поза межами списку
     */
    public Employee getEmployee(int number) {
        if (number < 1 || number > employees.size()) {
            throw new IllegalArgumentException("Немає працівника з номером " + number);
        }
        return employees.get(number - 1);
    }

    /**
     * Повертає копію списку працівників,
     * щоб зовнішній код не міг змінити список відділу
     *
     * @return новий список з працівниками відділу
     */
    public ArrayList<Employee> getEmployees() {
        return new ArrayList<>(employees);
    }

    /**
     * Повертає кількість працівників у відділі
     *
     * @return кількість працівників
     */
    public int getEmployeeCount() {
        return employees.size();
    }

    /**
     * Повертає сумарну зарплату всіх працівників відділу
     *
     * @return сума зарплат
     */
    public double getTotalSalary() {
        double total = 0;
        for (Employee employee : employees) {
            total += employee.getSalary();
        }
        return total;
    }

    /**
     * Повертає коротку інформацію про відділ
     *
     * @return текстове представлення відділу
     */
    @Override
    public String toString() {
        return "Department{name='" + name
                + "', employees=" + employees.size()
                + ", totalSalary=" + getTotalSalary() + "}";
    }
}
