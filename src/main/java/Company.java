import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.UUID;

public class Company {
    private static final int MAX_TEXT_LENGTH = 100;

    private String name;
    private String address;
    private ArrayList<Employee> employees;
    private ArrayList<Integer> quantities;

    public Company(String name, String address) {
        setName(name);
        setAddress(address);
        employees = new ArrayList<>();
        quantities = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = checkText(name, "Назва компанії");
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = checkText(address, "Адреса компанії");
    }

    public boolean addNewEmployee(Employee emp, int quantity) {
        if (emp == null) {
            throw new InvalidFieldValueException("Працівник не може бути порожнім");
        }
        if (quantity <= 0) {
            throw new InvalidFieldValueException("Кількість повинна бути більшою за нуль");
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

    public ArrayList<Employee> getEmployees() {
        return new ArrayList<>(employees);
    }

    public ArrayList<Employee> getSortedEmployees() {
        ArrayList<Employee> sorted = new ArrayList<>(employees);
        Collections.sort(sorted);
        return sorted;
    }

    public ArrayList<Employee> getSortedEmployees(Comparator<Employee> comparator) {
        if (comparator == null) {
            throw new InvalidFieldValueException("Критерій сортування не задано");
        }

        ArrayList<Employee> sorted = new ArrayList<>(employees);
        Collections.sort(sorted, comparator);
        return sorted;
    }

    public int getQuantity(Employee emp) {
        int index = employees.indexOf(emp);

        if (index < 0) {
            return 0;
        }
        return quantities.get(index).intValue();
    }

    public int getEmployeeCount() {
        return employees.size();
    }

    public int getTotalQuantity() {
        int total = 0;
        for (Integer quantity : quantities) {
            total += quantity.intValue();
        }
        return total;
    }

    public ArrayList<Employee> searchByName(String text) {
        ArrayList<Employee> result = new ArrayList<>();
        String lowerText = text.trim().toLowerCase();

        for (Employee employee : employees) {
            if (employee.getFullName().toLowerCase().contains(lowerText)) {
                result.add(employee);
            }
        }
        return result;
    }

    public ArrayList<Employee> searchByType(String className) {
        ArrayList<Employee> result = new ArrayList<>();

        for (Employee employee : employees) {
            if (employee.getClass().getSimpleName().equals(className)) {
                result.add(employee);
            }
        }
        return result;
    }

    public ArrayList<Employee> searchByPosition(Position position) {
        ArrayList<Employee> result = new ArrayList<>();

        for (Employee employee : employees) {
            if (employee.getPosition() == position) {
                result.add(employee);
            }
        }
        return result;
    }

    public ArrayList<Employee> searchBySalaryRange(double min, double max) {
        ArrayList<Employee> result = new ArrayList<>();

        for (Employee employee : employees) {
            if (employee.getSalary() >= min && employee.getSalary() <= max) {
                result.add(employee);
            }
        }
        return result;
    }

    public Employee findByUuid(UUID uuid) {
        if (uuid == null) {
            return null;
        }

        for (Employee employee : employees) {
            if (employee.getUuid().equals(uuid)) {
                return employee;
            }
        }
        return null;
    }

    public Employee findByUuid(String text) {
        return findByUuid(parseUuid(text));
    }

    public static UUID parseUuid(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidFieldValueException("UUID не може бути порожнім");
        }

        try {
            return UUID.fromString(text.trim());
        } catch (IllegalArgumentException e) {
            throw new InvalidFieldValueException("Некоректний формат UUID: " + text.trim());
        }
    }

    public boolean update(Employee existingObject, Employee newObject) {
        if (existingObject == null || newObject == null) {
            throw new InvalidFieldValueException("Працівник не може бути порожнім");
        }

        int index = employees.indexOf(existingObject);

        if (index < 0) {
            throw new ObjectNotFoundException("Працівника " + existingObject.getFullName()
                    + " не знайдено в компанії");
        }

        int sameIndex = employees.indexOf(newObject);

        if (sameIndex >= 0 && sameIndex != index) {
            int total = quantities.get(sameIndex).intValue() + quantities.get(index).intValue();
            quantities.set(sameIndex, Integer.valueOf(total));
            employees.remove(index);
            quantities.remove(index);
            return true;
        }

        employees.set(index, newObject);
        return true;
    }

    public boolean delete(Employee existingObject) {
        if (existingObject == null) {
            throw new InvalidFieldValueException("Працівник не може бути порожнім");
        }

        int index = employees.indexOf(existingObject);

        if (index < 0) {
            throw new ObjectNotFoundException("Працівника " + existingObject.getFullName()
                    + " не знайдено в компанії");
        }

        employees.remove(index);
        quantities.remove(index);
        return true;
    }

    public String toFileString() {
        return "Company;" + name.replace(';', ',') + ";" + address.replace(';', ',');
    }

    private static String checkText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidFieldValueException(fieldName + " не може бути порожньою");
        }
        if (value.trim().length() > MAX_TEXT_LENGTH) {
            throw new InvalidFieldValueException(fieldName + " не може бути довшою за "
                    + MAX_TEXT_LENGTH + " символів");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "Company{name='" + name + "', address='" + address
                + "', employees=" + employees.size()
                + ", totalQuantity=" + getTotalQuantity() + "}";
    }
}