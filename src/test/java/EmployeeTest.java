import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести класу Employee: перевірка валідації та винятків
 */
class EmployeeTest {

    /**
     * Створює коректного працівника для тестів
     */
    private Employee createValidEmployee() {
        return new RegularEmployee("Іван Петренко", Position.DEVELOPER, 25000, 3, 30,
                "ivan@gmail.com");
    }

    /**
     * Коректні дані: об'єкт створюється, поля зберігаються
     */
    @Test
    void shouldCreateEmployeeWithValidData() {
        Employee employee = createValidEmployee();

        assertEquals("Іван Петренко", employee.getFullName());
        assertEquals(Position.DEVELOPER, employee.getPosition());
        assertEquals(25000.0, employee.getSalary());
        assertEquals(3, employee.getExperience());
        assertEquals(30, employee.getAge());
        assertEquals("ivan@gmail.com", employee.getEmail());
    }

    /**
     * Від'ємна зарплата в сеттері викликає виняток
     */
    @Test
    void shouldThrowExceptionWhenInvalidValueInSetter() {
        Employee employee = createValidEmployee();

        assertThrows(IllegalArgumentException.class, () -> {
            employee.setSalary(-1);
        });
    }

    /**
     * Некоректні параметри конструктора викликають виняток
     */
    @Test
    void shouldThrowExceptionWhenInvalidConstructorData() {
        assertThrows(IllegalArgumentException.class, () -> {
            new RegularEmployee("", Position.DEVELOPER, -5, -1, 10, null);
        });
    }

    /**
     * Вік поза межами 16..100 викликає виняток
     */
    @Test
    void shouldThrowExceptionWhenInvalidAge() {
        Employee employee = createValidEmployee();

        assertThrows(IllegalArgumentException.class, () -> {
            employee.setAge(15);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            employee.setAge(101);
        });
    }

    /**
     * Некоректний email викликає виняток
     */
    @Test
    void shouldThrowExceptionWhenInvalidEmail() {
        Employee employee = createValidEmployee();

        assertThrows(IllegalArgumentException.class, () -> {
            employee.setEmail("ivan.gmail.com");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            employee.setEmail("ivan@gmail");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            employee.setEmail("   ");
        });
    }

    /**
     * Відсутня посада (null) в сеттері викликає виняток
     */
    @Test
    void shouldThrowExceptionWhenEmptyPosition() {
        Employee employee = createValidEmployee();

        assertThrows(IllegalArgumentException.class, () -> {
            employee.setPosition(null);
        });
    }

    /**
     * Після невдалого виклику сеттера старе значення не змінюється
     */
    @Test
    void shouldKeepOldValueAfterInvalidSetter() {
        Employee employee = createValidEmployee();

        assertThrows(IllegalArgumentException.class, () -> {
            employee.setExperience(80);
        });
        assertEquals(3, employee.getExperience());
    }
}