import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomExceptionTest {
    private Company company;
    private Employee existing;
    private Employee missing;

    @BeforeEach
    void setUp() {
        company = new Company("ТОВ Тест", "м. Суми");
        existing = new RegularEmployee("Іван Петренко", Position.DEVELOPER,
                25000, 3, 30, "ivan@gmail.com");
        missing = new RegularEmployee("Олег Бойко", Position.MANAGER,
                40000, 5, 35, "oleg@gmail.com");
        company.addNewEmployee(existing, 1);
    }

    @Test
    void shouldThrowObjectNotFoundExceptionWhenDeletingNonExistingEmployee() {
        assertThrows(ObjectNotFoundException.class, () -> company.delete(missing));
        assertEquals(1, company.getEmployeeCount());
    }

    @Test
    void shouldThrowObjectNotFoundExceptionWhenUpdatingNonExistingEmployee() {
        Employee changed = missing.copy();
        changed.setSalary(50000);

        assertThrows(ObjectNotFoundException.class, () -> company.update(missing, changed));
        assertEquals(existing, company.getEmployees().get(0));
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionForNegativeSalary() {
        assertThrows(InvalidFieldValueException.class, () -> existing.setSalary(-100));
        assertEquals(25000.0, existing.getSalary());
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionForInvalidAge() {
        assertThrows(InvalidFieldValueException.class, () -> new RegularEmployee("Анна Коваль",
                Position.TESTER, 15000, 1, 10, "anna@gmail.com"));
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionForInvalidEmail() {
        assertThrows(InvalidFieldValueException.class, () -> existing.setEmail("ivan.gmail.com"));
    }

    @Test
    void shouldDeleteExistingEmployeeWithoutException() {
        assertTrue(company.delete(existing));
        assertEquals(0, company.getEmployeeCount());
    }
}