import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

/**
 * Автотести класу Department (агрегація працівників)
 */
class DepartmentTest {
    private Department department;
    private Employee developer;
    private Employee manager;

    /**
     * Створює відділ з двома працівниками перед кожним тестом
     */
    @BeforeEach
    void setUp() {
        department = new Department("IT-відділ");
        developer = new Employee("Іван Петренко", Position.DEVELOPER,
                25000, 3, 30, "ivan@gmail.com");
        manager = new Employee("Ольга Коваль", Position.MANAGER,
                30000, 7, 35, "olga@gmail.com");

        department.addEmployee(developer);
        department.addEmployee(manager);
    }

    /**
     * Працівники додаються до відділу, можна отримати їх за номером
     */
    @Test
    void shouldAddEmployees() {
        assertEquals(2, department.getEmployeeCount());
        assertSame(developer, department.getEmployee(1));
        assertSame(manager, department.getEmployee(2));
    }

    /**
     * Додавання null викликає виняток
     */
    @Test
    void shouldThrowExceptionWhenAddNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            department.addEmployee(null);
        });
        assertEquals(2, department.getEmployeeCount());
    }

    /**
     * Неіснуючий номер працівника викликає виняток
     */
    @Test
    void shouldThrowExceptionWhenWrongNumber() {
        assertThrows(IllegalArgumentException.class, () -> {
            department.getEmployee(0);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            department.getEmployee(3);
        });
    }

    /**
     * Сумарна зарплата відділу рахується правильно
     */
    @Test
    void shouldCalculateTotalSalary() {
        assertEquals(55000.0, department.getTotalSalary());
    }

    /**
     * getEmployees повертає копію: її зміна не впливає на відділ
     */
    @Test
    void shouldReturnCopyOfEmployees() {
        ArrayList<Employee> copy = department.getEmployees();
        copy.clear();

        assertEquals(2, department.getEmployeeCount());
    }

    /**
     * Порожня назва відділу викликає виняток
     */
    @Test
    void shouldThrowExceptionWhenEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Department("   ");
        });
    }
}
