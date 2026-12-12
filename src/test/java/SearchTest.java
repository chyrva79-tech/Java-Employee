import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

/**
 * Автотести методів пошуку в драйвері Main
 */
class SearchTest {
    private ArrayList<Employee> employees;

    /**
     * Створює список з працівниками всіх п'яти класів перед кожним тестом
     */
    @BeforeEach
    void setUp() {
        employees = new ArrayList<>();
        employees.add(new Employee("Іван Петренко", Position.DEVELOPER, 25000, 3, 30,
                "ivan@gmail.com"));
        employees.add(new ContractEmployee("Оля Коваль", Position.TESTER, 20000, 1, 22,
                "olya@gmail.com", 6, "EPAM"));
        employees.add(new FullTimeEmployee("Петро Сидоренко", Position.MANAGER, 30000,
                5, 35, "petro@ukr.net", 24, 10000));
        employees.add(new Intern("Аня Мельник", Position.TESTER, 10000, 0, 20,
                "anya@gmail.com", 6, "SoftServe", "СумДУ", 3000));
        employees.add(new Manager("Олег Бойко", Position.MANAGER, 50000, 10, 40,
                "oleg@gmail.com", 24, 20000, 5, 1000));
    }

    /**
     * Пошук за частиною ПІБ без урахування регістру
     */
    @Test
    void shouldSearchByName() {
        ArrayList<Employee> result = Main.searchByName(employees, "пет");

        assertEquals(2, result.size());
        assertEquals("Іван Петренко", result.get(0).getFullName());
        assertEquals("Петро Сидоренко", result.get(1).getFullName());
    }

    /**
     * Пошук за типом повертає лише об'єкти точного класу
     */
    @Test
    void shouldSearchByType() {
        assertEquals(1, Main.searchByType(employees, "ContractEmployee").size());
        assertEquals(1, Main.searchByType(employees, "Intern").size());
        assertTrue(Main.searchByType(employees, "Manager").get(0) instanceof Manager);
    }

    /**
     * Пошук за посадою
     */
    @Test
    void shouldSearchByPosition() {
        assertEquals(2, Main.searchByPosition(employees, Position.TESTER).size());
        assertEquals(2, Main.searchByPosition(employees, Position.MANAGER).size());
        assertEquals(1, Main.searchByPosition(employees, Position.DEVELOPER).size());
    }

    /**
     * Пошук за діапазоном зарплати включає межі
     */
    @Test
    void shouldSearchBySalaryRangeInclusive() {
        ArrayList<Employee> result = Main.searchBySalaryRange(employees, 20000, 30000);

        assertEquals(3, result.size());
        assertEquals(5, Main.searchBySalaryRange(employees, 0, 50000).size());
    }

    /**
     * Якщо нічого не знайдено, повертається порожній список
     */
    @Test
    void shouldReturnEmptyWhenNothingFound() {
        assertTrue(Main.searchByName(employees, "Шевченко").isEmpty());
        assertTrue(Main.searchByPosition(employees, Position.DIRECTOR).isEmpty());
        assertTrue(Main.searchBySalaryRange(employees, 60000, 90000).isEmpty());
        assertTrue(Main.searchByName(new ArrayList<Employee>(), "Іван").isEmpty());
    }

    /**
     * Пошук не змінює колекцію: розмір, порядок і самі об'єкти ті самі
     */
    @Test
    void shouldNotChangeCollection() {
        ArrayList<Employee> before = new ArrayList<>(employees);

        Main.searchByName(employees, "о");
        Main.searchByType(employees, "Employee");
        Main.searchByPosition(employees, Position.TESTER);
        Main.searchBySalaryRange(employees, 0, 100000);

        assertEquals(before.size(), employees.size());
        for (int i = 0; i < before.size(); i++) {
            assertSame(before.get(i), employees.get(i));
        }
    }

    /**
     * Результат пошуку - окремий список: його зміна не впливає на колекцію
     */
    @Test
    void shouldReturnNewList() {
        ArrayList<Employee> result = Main.searchByPosition(employees, Position.TESTER);
        result.clear();

        assertEquals(5, employees.size());
        assertNotSame(employees, Main.searchBySalaryRange(employees, 0, 100000));
    }
}