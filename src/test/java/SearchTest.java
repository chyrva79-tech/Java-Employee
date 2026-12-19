import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

/**
 * Автотести методів пошуку класу Company
 */
class SearchTest {
    private Company company;

    /**
     * Створює компанію з працівниками всіх п'яти класів перед кожним тестом
     */
    @BeforeEach
    void setUp() {
        company = new Company("ТОВ Софт Груп", "м. Суми");
        ArrayList<Employee> employees = new ArrayList<>();
        employees.add(new RegularEmployee("Іван Петренко", Position.DEVELOPER, 25000, 3, 30,
                "ivan@gmail.com"));
        employees.add(new ContractEmployee("Оля Коваль", Position.TESTER, 20000, 1, 22,
                "olya@gmail.com", 6, "EPAM"));
        employees.add(new FullTimeEmployee("Петро Сидоренко", Position.MANAGER, 30000,
                5, 35, "petro@ukr.net", 24, 10000));
        employees.add(new Intern("Аня Мельник", Position.TESTER, 10000, 0, 20,
                "anya@gmail.com", 6, "SoftServe", "СумДУ", 3000));
        employees.add(new Manager("Олег Бойко", Position.MANAGER, 50000, 10, 40,
                "oleg@gmail.com", 24, 20000, 5, 1000));

        for (Employee employee : employees) {
            company.addNewEmployee(employee, 1);
        }
    }

    /**
     * Пошук за частиною ПІБ без урахування регістру
     */
    @Test
    void shouldSearchByName() {
        ArrayList<Employee> result = company.searchByName("пет");

        assertEquals(2, result.size());
        assertEquals("Іван Петренко", result.get(0).getFullName());
        assertEquals("Петро Сидоренко", result.get(1).getFullName());
    }

    /**
     * Пошук за типом повертає лише об'єкти точного класу
     */
    @Test
    void shouldSearchByType() {
        assertEquals(1, company.searchByType("ContractEmployee").size());
        assertEquals(1, company.searchByType("Intern").size());
        assertTrue(company.searchByType("Manager").get(0) instanceof Manager);
    }

    /**
     * Пошук за посадою
     */
    @Test
    void shouldSearchByPosition() {
        assertEquals(2, company.searchByPosition(Position.TESTER).size());
        assertEquals(2, company.searchByPosition(Position.MANAGER).size());
        assertEquals(1, company.searchByPosition(Position.DEVELOPER).size());
    }

    /**
     * Пошук за діапазоном зарплати включає межі
     */
    @Test
    void shouldSearchBySalaryRangeInclusive() {
        ArrayList<Employee> result = company.searchBySalaryRange(20000, 30000);

        assertEquals(3, result.size());
        assertEquals(5, company.searchBySalaryRange(0, 50000).size());
    }

    /**
     * Якщо нічого не знайдено, повертається порожній список
     */
    @Test
    void shouldReturnEmptyWhenNothingFound() {
        assertTrue(company.searchByName("Шевченко").isEmpty());
        assertTrue(company.searchByPosition(Position.DIRECTOR).isEmpty());
        assertTrue(company.searchBySalaryRange(60000, 90000).isEmpty());
        assertTrue(new Company("Порожня", "м. Київ").searchByName("Іван").isEmpty());
    }

    /**
     * Пошук не змінює колекцію: розмір, порядок і самі об'єкти ті самі
     */
    @Test
    void shouldNotChangeCollection() {
        ArrayList<Employee> before = company.getEmployees();

        company.searchByName("о");
        company.searchByType("Employee");
        company.searchByPosition(Position.TESTER);
        company.searchBySalaryRange(0, 100000);

        ArrayList<Employee> after = company.getEmployees();
        assertEquals(before.size(), after.size());
        for (int i = 0; i < before.size(); i++) {
            assertSame(before.get(i), after.get(i));
            assertEquals(1, company.getQuantity(after.get(i)));
        }
    }

    /**
     * Результат пошуку - окремий список: його зміна не впливає на колекцію
     */
    @Test
    void shouldReturnNewList() {
        ArrayList<Employee> result = company.searchByPosition(Position.TESTER);
        result.clear();

        assertEquals(5, company.getEmployeeCount());
        assertEquals(2, company.searchByPosition(Position.TESTER).size());
    }
}