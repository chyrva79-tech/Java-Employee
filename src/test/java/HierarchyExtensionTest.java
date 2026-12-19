import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

/**
 * Автотести нових класів ієрархії Intern та Manager
 * і поліморфізму всіх п'яти класів в одній колекції
 */
class HierarchyExtensionTest {

    /**
     * Створює коректного стажера
     */
    private Intern createIntern() {
        return new Intern("Аня Мельник", Position.TESTER, 10000, 0, 20,
                "anya@gmail.com", 6, "SoftServe", "СумДУ", 3000);
    }

    /**
     * Створює коректного керівника команди
     */
    private Manager createManager() {
        return new Manager("Олег Бойко", Position.MANAGER, 50000, 10, 40,
                "oleg@gmail.com", 24, 20000, 5, 1000);
    }

    /**
     * Нові класи наслідують усю ланку ієрархії і зберігають власні поля
     */
    @Test
    void shouldCreateNewHierarchyObjects() {
        Intern intern = createIntern();
        Manager manager = createManager();

        assertTrue(intern instanceof ContractEmployee);
        assertTrue(intern instanceof Employee);
        assertTrue(manager instanceof FullTimeEmployee);
        assertTrue(manager instanceof Employee);
        assertEquals("СумДУ", intern.getUniversity());
        assertEquals(3000.0, intern.getStipend());
        assertEquals(6, intern.getContractMonths());
        assertEquals(5, manager.getTeamSize());
        assertEquals(1000.0, manager.getBonusPerMember());
        assertEquals(24, manager.getVacationDays());
    }

    /**
     * Некоректні власні поля нових класів викликають виняток
     */
    @Test
    void shouldThrowExceptionWhenInvalidNewFields() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Intern("Аня Мельник", Position.TESTER, 10000, 0, 20,
                    "anya@gmail.com", 6, "SoftServe", "", 3000);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Intern("Аня Мельник", Position.TESTER, 10000, 0, 20,
                    "anya@gmail.com", 6, "SoftServe", "СумДУ", -1);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Manager("Олег Бойко", Position.MANAGER, 50000, 10, 40,
                    "oleg@gmail.com", 24, 20000, 0, 1000);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Manager("Олег Бойко", Position.MANAGER, 50000, 10, 40,
                    "oleg@gmail.com", 24, 20000, 5, -100);
        });
    }

    /**
     * Валідація батьківських класів працює і для нових класів
     */
    @Test
    void shouldValidateParentFields() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Intern("Аня Мельник", Position.TESTER, 10000, 0, 20,
                    "anya@gmail.com", 0, "SoftServe", "СумДУ", 3000);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Manager("Олег Бойко", Position.MANAGER, 50000, 10, 40,
                    "oleg@gmail.com", 70, 20000, 5, 1000);
        });
    }

    /**
     * Розрахунок доходу нових класів доповнює батьківський
     */
    @Test
    void shouldCalculateIncomeForNewClasses() {
        Manager manager = createManager();

        assertEquals(78000.0, createIntern().calculateAnnualIncome());
        assertEquals(5000.0, manager.calculateTeamAllowance());
        assertEquals(680000.0, manager.calculateAnnualIncome());
    }

    /**
     * Об'єкти всіх п'яти класів в одному ArrayList<Employee>
     * обробляються власними перевизначеними методами
     */
    @Test
    void shouldDemonstratePolymorphismForAllClasses() {
        ArrayList<Employee> employees = new ArrayList<>();
        employees.add(new RegularEmployee("Іван Петренко", Position.DEVELOPER, 25000, 3, 30,
                "ivan@gmail.com"));
        employees.add(new ContractEmployee("Оля Коваль", Position.TESTER, 20000, 1, 22,
                "olya@gmail.com", 6, "EPAM"));
        employees.add(new FullTimeEmployee("Петро Сидоренко", Position.MANAGER, 30000,
                5, 35, "petro@ukr.net", 24, 10000));
        employees.add(createIntern());
        employees.add(createManager());

        String[] prefixes = {"Employee{", "ContractEmployee{", "FullTimeEmployee{",
                "Intern{", "Manager{"};
        String[] types = {"Працівник", "Працівник за контрактом", "Штатний працівник",
                "Стажер", "Керівник команди"};
        double[] incomes = {300000, 120000, 370000, 78000, 680000};

        assertEquals(5, employees.size());
        for (int i = 0; i < employees.size(); i++) {
            assertTrue(employees.get(i).toString().startsWith(prefixes[i]));
            assertEquals(types[i], employees.get(i).getTypeName());
            assertEquals(incomes[i], employees.get(i).calculateAnnualIncome());
        }
    }

    /**
     * Копія через посилання Employee має той самий клас
     */
    @Test
    void shouldCopyNewClassesWithSameType() {
        Employee intern = createIntern();
        Employee manager = createManager();

        Employee internCopy = intern.copy();
        Employee managerCopy = manager.copy();

        assertTrue(internCopy instanceof Intern);
        assertTrue(managerCopy instanceof Manager);
        assertEquals(intern, internCopy);
        assertEquals(manager, managerCopy);
        assertNotSame(intern, internCopy);
    }

    /**
     * Нащадок не дорівнює батьківському об'єкту з тими самими полями
     */
    @Test
    void shouldNotEqualParentClass() {
        ContractEmployee contract = new ContractEmployee("Аня Мельник", Position.TESTER,
                10000, 0, 20, "anya@gmail.com", 6, "SoftServe");

        assertNotEquals(contract, createIntern());
        assertNotEquals(createIntern(), contract);
    }
}