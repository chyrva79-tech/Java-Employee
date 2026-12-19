import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Автотести читання та запису компанії з працівниками у файл
 */
class FileManagerTest {

    @TempDir
    File tempDir;

    /**
     * Створює компанію з працівниками всіх п'яти класів
     */
    private Company createCompany() {
        Company company = new Company("ТОВ Софт Груп", "м. Суми");
        company.addNewEmployee(new RegularEmployee("Іван Петренко", Position.DEVELOPER, 25000,
                3, 30, "ivan@gmail.com"), 1);
        company.addNewEmployee(new ContractEmployee("Оля Коваль", Position.TESTER, 20000,
                1, 22, "olya@gmail.com", 6, "EPAM"), 1);
        company.addNewEmployee(new FullTimeEmployee("Петро Сидоренко", Position.MANAGER,
                30000, 5, 35, "petro@ukr.net", 24, 10000), 2);
        company.addNewEmployee(new Intern("Аня Мельник", Position.TESTER, 10000, 0, 20,
                "anya@gmail.com", 6, "SoftServe", "СумДУ", 3000), 1);
        company.addNewEmployee(new Manager("Олег Бойко", Position.MANAGER, 50000, 10, 40,
                "oleg@gmail.com", 24, 20000, 5, 1000), 3);
        return company;
    }

    /**
     * Записана у файл компанія зчитується назад без змін:
     * назва, адреса, працівники всіх типів і їхня кількість
     */
    @Test
    void shouldSaveAndLoadCompany() {
        Company original = createCompany();
        String fileName = new File(tempDir, "test.txt").getPath();

        assertTrue(FileManager.saveCompany(original, fileName));
        Company loaded = FileManager.loadCompany(fileName);

        assertEquals(original.getName(), loaded.getName());
        assertEquals(original.getAddress(), loaded.getAddress());

        ArrayList<Employee> before = original.getEmployees();
        ArrayList<Employee> after = loaded.getEmployees();
        assertEquals(before.size(), after.size());
        for (int i = 0; i < before.size(); i++) {
            assertEquals(before.get(i).getClass(), after.get(i).getClass());
            assertEquals(before.get(i), after.get(i));
            assertEquals(original.getQuantity(before.get(i)),
                    loaded.getQuantity(after.get(i)));
        }
    }

    /**
     * Повторний запис зчитаних даних дає той самий результат (формат стабільний)
     */
    @Test
    void shouldKeepFormatStable() {
        String first = new File(tempDir, "first.txt").getPath();
        String second = new File(tempDir, "second.txt").getPath();

        FileManager.saveCompany(createCompany(), first);
        FileManager.saveCompany(FileManager.loadCompany(first), second);

        Company fromFirst = FileManager.loadCompany(first);
        Company fromSecond = FileManager.loadCompany(second);

        assertEquals(fromFirst.toString(), fromSecond.toString());
        assertEquals(fromFirst.getEmployees(), fromSecond.getEmployees());
    }

    /**
     * Некоректні рядки пропускаються, однакові працівники об'єднуються
     */
    @Test
    void shouldSkipInvalidLinesAndMergeDuplicates() throws IOException {
        File file = new File(tempDir, "bad.txt");

        try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
            writer.write("Company;ТОВ Софт Груп;м. Суми\n");
            writer.write("Employee;Іван Петренко;DEVELOPER;25000.0;3;30;ivan@gmail.com;2\n");
            writer.write("Boss;Хтось;DEVELOPER;1.0;1;30;a@b.com;1\n");
            writer.write("Employee;Іван;KING;25000.0;3;30;ivan@gmail.com;1\n");
            writer.write("Employee;Іван;DEVELOPER;25000.0;3;30;ivan@gmail.com;abc\n");
            writer.write("Employee;Іван;DEVELOPER;25000.0;3;30;ivan@gmail.com;0\n");
            writer.write("Employee;Іван;DEVELOPER;25000.0;3;30;ivan@gmail.com\n");
            writer.write("\n");
            writer.write("Employee;Іван Петренко;DEVELOPER;25000.0;3;30;ivan@gmail.com;3\n");
        }

        Company company = FileManager.loadCompany(file.getPath());

        assertEquals("ТОВ Софт Груп", company.getName());
        assertEquals(1, company.getEmployeeCount());
        assertEquals(5, company.getTotalQuantity());
    }

    /**
     * Без рядка компанії створюється компанія за замовчуванням,
     * а працівники все одно зчитуються
     */
    @Test
    void shouldUseDefaultCompanyWhenHeaderMissing() throws IOException {
        File file = new File(tempDir, "noheader.txt");

        try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
            writer.write("Employee;Іван Петренко;DEVELOPER;25000.0;3;30;ivan@gmail.com;1\n");
        }

        Company company = FileManager.loadCompany(file.getPath());

        assertEquals("Компанія", company.getName());
        assertEquals(1, company.getEmployeeCount());
    }

    /**
     * Відсутній файл дає порожню компанію без помилки
     */
    @Test
    void shouldReturnEmptyCompanyWhenFileMissing() {
        String fileName = new File(tempDir, "missing.txt").getPath();

        Company company = FileManager.loadCompany(fileName);

        assertEquals(0, company.getEmployeeCount());
    }

    /**
     * Розбір одного рядка створює об'єкт потрібного класу
     */
    @Test
    void shouldParseLine() {
        Employee employee = FileManager.parseLine(
                "Intern;Аня Мельник;TESTER;10000.0;0;20;anya@gmail.com;6;SoftServe;СумДУ;3000.0");

        assertTrue(employee instanceof Intern);
        assertEquals("СумДУ", ((Intern) employee).getUniversity());
        assertEquals(78000.0, employee.calculateAnnualIncome());
    }

    /**
     * Символ ';' у тексті не ламає формат файлу
     */
    @Test
    void shouldReplaceSeparatorInText() {
        ContractEmployee employee = new ContractEmployee("Оля;Коваль", Position.TESTER,
                20000, 1, 22, "olya@gmail.com", 6, "EPAM;UA");

        Employee loaded = FileManager.parseLine(employee.toFileString());

        assertEquals("Оля,Коваль", loaded.getFullName());
        assertEquals("EPAM,UA", ((ContractEmployee) loaded).getCompany());
    }
}