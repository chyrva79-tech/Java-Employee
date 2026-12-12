import java.util.ArrayList;

/**
 * Клас компанії (агрегація)
 * Компанія містить колекцію працівників ArrayList<Employee>
 * і паралельну колекцію ArrayList<Integer> з кількістю ставок кожного працівника
 * Працівники існують незалежно від компанії
 */
public class Company {
    private static final int MAX_TEXT_LENGTH = 100;

    private String name;
    private String address;
    private ArrayList<Employee> employees;
    private ArrayList<Integer> quantities;

    /**
     * Створює компанію без працівників
     *
     * @param name назва компанії
     * @param address адреса компанії
     * @throws IllegalArgumentException якщо назва або адреса некоректні
     */
    public Company(String name, String address) {
        setName(name);
        setAddress(address);
        employees = new ArrayList<>();
        quantities = new ArrayList<>();
    }

    /**
     * Повертає назву компанії
     *
     * @return назва компанії
     */
    public String getName() {
        return name;
    }

    /**
     * Встановлює назву компанії
     *
     * @param name назва компанії
     * @throws IllegalArgumentException якщо назва порожня або задовга
     */
    public void setName(String name) {
        this.name = checkText(name, "Назва компанії");
    }

    /**
     * Повертає адресу компанії
     *
     * @return адреса компанії
     */
    public String getAddress() {
        return address;
    }

    /**
     * Встановлює адресу компанії
     *
     * @param address адреса компанії
     * @throws IllegalArgumentException якщо адреса порожня або задовга
     */
    public void setAddress(String address) {
        this.address = checkText(address, "Адреса компанії");
    }

    /**
     * Додає працівника до компанії
     * Якщо такий самий працівник (equals) уже є, збільшує його кількість ставок
     *
     * @param emp працівник
     * @param quantity кількість ставок, яку додаємо
     * @return true, якщо додано нового працівника; false, якщо оновлено кількість
     * @throws IllegalArgumentException якщо працівник null або кількість не додатна
     */
    public boolean addNewEmployee(Employee emp, int quantity) {
        if (emp == null) {
            throw new IllegalArgumentException("Працівник не може бути порожнім");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Кількість повинна бути більшою за нуль");
        }

        int index = employees.indexOf(emp);

        if (index >= 0) {
            Integer current = quantities.get(index);
            quantities.set(index, Integer.valueOf(current.intValue() + quantity));
            return false;
        }

        employees.add(emp);
        quantities.add(Integer.valueOf(quantity));
        return true;
    }

    /**
     * Повертає копію списку працівників
     * Копія потрібна, щоб зовнішній код не міг змінити колекцію компанії
     *
     * @return новий список працівників
     */
    public ArrayList<Employee> getEmployees() {
        return new ArrayList<>(employees);
    }

    /**
     * Повертає кількість ставок працівника
     *
     * @param emp працівник
     * @return кількість ставок або 0, якщо такого працівника немає
     */
    public int getQuantity(Employee emp) {
        int index = employees.indexOf(emp);

        if (index < 0) {
            return 0;
        }
        return quantities.get(index).intValue();
    }

    /**
     * Повертає кількість різних працівників у компанії
     *
     * @return кількість працівників
     */
    public int getEmployeeCount() {
        return employees.size();
    }

    /**
     * Повертає загальну кількість ставок усіх працівників
     *
     * @return сума кількостей
     */
    public int getTotalQuantity() {
        int total = 0;
        for (Integer quantity : quantities) {
            total += quantity.intValue();
        }
        return total;
    }

    /**
     * Перевіряє текстове поле: не порожнє і не довше 100 символів
     *
     * @param value значення для перевірки
     * @param fieldName назва поля для повідомлення про помилку
     * @return значення без зайвих пробілів
     * @throws IllegalArgumentException якщо значення некоректне
     */
    private static String checkText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " не може бути порожньою");
        }
        if (value.trim().length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException(fieldName + " не може бути довшою за "
                    + MAX_TEXT_LENGTH + " символів");
        }
        return value.trim();
    }

    /**
     * Повертає коротку інформацію про компанію
     *
     * @return інформація про компанію
     */
    @Override
    public String toString() {
        return "Company{name='" + name + "', address='" + address
                + "', employees=" + employees.size()
                + ", totalQuantity=" + getTotalQuantity() + "}";
    }
}