import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

/**
 * Автотести похідних класів ContractEmployee та FullTimeEmployee
 * і поліморфізму через список базового типу
 */
class DerivedEmployeeTest {

    /**
     * Створює коректного працівника за контрактом
     */
    private ContractEmployee createContract() {
        return new ContractEmployee("Оля Коваль", Position.TESTER, 20000, 1, 22,
                "olya@gmail.com", 6, "EPAM");
    }

    /**
     * Створює коректного штатного працівника
     */
    private FullTimeEmployee createFullTime() {
        return new FullTimeEmployee("Петро Сидоренко", Position.MANAGER, 30000, 5, 35,
                "petro@ukr.net", 24, 10000);
    }

    /**
     * Похідні класи є нащадками Employee і зберігають власні поля
     */
    @Test
    void shouldCreateDerivedObjects() {
        ContractEmployee contract = createContract();
        FullTimeEmployee fullTime = createFullTime();

        assertTrue(contract instanceof Employee);
        assertTrue(fullTime instanceof Employee);
        assertEquals(6, contract.getContractMonths());
        assertEquals("EPAM", contract.getCompany());
        assertEquals(24, fullTime.getVacationDays());
        assertEquals(10000.0, fullTime.getAnnualBonus());
    }

    /**
     * Некоректні власні поля похідних класів викликають виняток
     */
    @Test
    void shouldThrowExceptionWhenInvalidDerivedData() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ContractEmployee("Оля Коваль", Position.TESTER, 20000, 1, 22,
                    "olya@gmail.com", 0, "EPAM");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new ContractEmployee("Оля Коваль", Position.TESTER, 20000, 1, 22,
                    "olya@gmail.com", 6, " ");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new FullTimeEmployee("Петро Сидоренко", Position.MANAGER, 30000, 5, 35,
                    "petro@ukr.net", 61, 10000);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new FullTimeEmployee("Петро Сидоренко", Position.MANAGER, 30000, 5, 35,
                    "petro@ukr.net", 24, -1);
        });
    }

    /**
     * Валідація базового класу працює і для похідних
     */
    @Test
    void shouldValidateBaseFieldsInDerived() {
        assertThrows(IllegalArgumentException.class, () -> {
            new FullTimeEmployee("Петро Сидоренко", Position.MANAGER, -100, 5, 35,
                    "petro@ukr.net", 24, 10000);
        });
    }

    /**
     * Перевизначений метод розрахунку доходу дає різні результати
     */
    @Test
    void shouldCalculateIncomeDifferently() {
        Employee base = new RegularEmployee("Іван Петренко", Position.DEVELOPER, 25000, 3, 30,
                "ivan@gmail.com");
        Employee contract = createContract();
        Employee fullTime = createFullTime();

        assertEquals(300000.0, base.calculateAnnualIncome());
        assertEquals(120000.0, contract.calculateAnnualIncome());
        assertEquals(370000.0, fullTime.calculateAnnualIncome());
    }

    /**
     * Об'єкти різних типів в одному ArrayList<Employee>
     * виводяться власними перевизначеними методами
     */
    @Test
    void shouldDemonstratePolymorphismInList() {
        ArrayList<Employee> employees = new ArrayList<>();
        employees.add(new RegularEmployee("Іван Петренко", Position.DEVELOPER, 25000, 3, 30,
                "ivan@gmail.com"));
        employees.add(createContract());
        employees.add(createFullTime());

        String[] prefixes = {"Employee{", "ContractEmployee{", "FullTimeEmployee{"};
        String[] types = {"Працівник", "Працівник за контрактом", "Штатний працівник"};

        for (int i = 0; i < employees.size(); i++) {
            assertTrue(employees.get(i).toString().startsWith(prefixes[i]));
            assertEquals(types[i], employees.get(i).getTypeName());
        }
    }

    /**
     * copy() через посилання Employee створює копію того самого класу
     */
    @Test
    void shouldCopyWithSameType() {
        Employee original = createContract();
        Employee copy = original.copy();

        assertTrue(copy instanceof ContractEmployee);
        assertEquals(original, copy);
        assertNotSame(original, copy);
    }

    /**
     * Об'єкти різних класів з однаковими базовими полями не рівні
     */
    @Test
    void shouldNotEqualDifferentClasses() {
        Employee base = new RegularEmployee("Оля Коваль", Position.TESTER, 20000, 1, 22,
                "olya@gmail.com");

        assertNotEquals(base, createContract());
        assertNotEquals(createContract(), base);
    }
}