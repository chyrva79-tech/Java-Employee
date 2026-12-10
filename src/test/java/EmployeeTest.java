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
        return new Employee("Іван Петренко", Position.DEVELOPER, 25000, 3, 30,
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
            new Employee("", Position.DEVELOPER, -5, -1, 10, null);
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

    /**
     * Конструктор копіювання створює рівний, але окремий об'єкт
     */
    @Test
    void shouldCreateEqualCopyWithCopyConstructor() {
        Employee original = createValidEmployee();
        Employee copy = new Employee(original);

        assertEquals(original, copy);
        assertNotSame(original, copy);

        copy.setSalary(30000);
        assertEquals(25000.0, original.getSalary());
    }

    /**
     * Копіювання null викликає виняток
     */
    @Test
    void shouldThrowExceptionWhenCopyNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Employee(null);
        });
    }

    /**
     * Статичний лічильник збільшується при створенні та копіюванні
     */
    @Test
    void shouldIncreaseCounterWhenEmployeeCreated() {
        int before = Employee.getCreatedCount();

        Employee employee = createValidEmployee();
        new Employee(employee);

        assertEquals(before + 2, Employee.getCreatedCount());
    }

    /**
     * Невдале створення не збільшує статичний лічильник
     */
    @Test
    void shouldNotIncreaseCounterWhenCreationFails() {
        int before = Employee.getCreatedCount();

        assertThrows(IllegalArgumentException.class, () -> {
            new Employee("Іван", Position.TESTER, 1000, 1, 5, "ivan@gmail.com");
        });

        assertEquals(before, Employee.getCreatedCount());
    }

    /**
     * Перелік Position містить назви посад українською
     */
    @Test
    void shouldReturnPositionTitle() {
        assertEquals("Розробник", Position.DEVELOPER.getTitle());
        assertEquals(Position.MANAGER, Position.valueOf("MANAGER"));
    }
}
