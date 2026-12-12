import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Автотести читання та запису працівників у файл
 */
class FileManagerTest {

    @TempDir
    File tempDir;

    /**
     * Створює список з об'єктами всіх п'яти класів ієрархії
     */
    private ArrayList<Employee> createAllTypes() {
        ArrayList<Employee> employees = new ArrayList<>();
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
        return employees;
    }

    /**
     * Записані у файл об'єкти всіх типів зчитуються назад без змін
     */
    @Test
    void shouldSaveAndLoadAllTypes() {
        ArrayList<Employee> original = createAllTypes();
        String fileName = new File(tempDir, "test.txt").getPath();

        assertTrue(FileManager.save(original, fileName));
        ArrayList<Employee> loaded = FileManager.load(fileName);

        assertEquals(original.size(), loaded.size());
        for (int i = 0; i < original.size(); i++) {
            assertEquals(original.get(i).getClass(), loaded.get(i).getClass());
            assertEquals(original.get(i), loaded.get(i));
        }
    }

    /**
     * Повторний запис зчитаних даних дає той самий файл (формат стабільний)
     */
    @Test
    void shouldKeepFormatStable() {
        String first = new File(tempDir, "first.txt").getPath();
        String second = new File(tempDir, "second.txt").getPath();

        FileManager.save(createAllTypes(), first);
        FileManager.save(FileManager.load(first), second);

        ArrayList<Employee> fromFirst = FileManager.load(first);
        ArrayList<Employee> fromSecond = FileManager.load(second);

        assertEquals(fromFirst.size(), fromSecond.size());
        for (int i = 0; i < fromFirst.size(); i++) {
            assertEquals(fromFirst.get(i).toFileString(), fromSecond.get(i).toFileString());
        }
    }

    /**
     * Некоректні рядки пропускаються, коректні зчитуються
     */
    @Test
    void shouldSkipInvalidLines() throws IOException {
        File file = new File(tempDir, "bad.txt");

        try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
            writer.write("Employee;Іван Петренко;DEVELOPER;25000.0;3;30;ivan@gmail.com\n");
            writer.write("Boss;Хтось;DEVELOPER;1.0;1;30;a@b.com\n");
            writer.write("Employee;Іван;KING;25000.0;3;30;ivan@gmail.com\n");
            writer.write("Employee;Іван;DEVELOPER;abc;3;30;ivan@gmail.com\n");
            writer.write("Employee;Іван;DEVELOPER;25000.0;3;10;ivan@gmail.com\n");
            writer.write("ContractEmployee;Оля;TESTER;20000.0;1;22;olya@gmail.com;6\n");
            writer.write("\n");
            writer.write("Manager;Олег Бойко;MANAGER;50000.0;10;40;oleg@gmail.com;24;20000.0;5;1000.0\n");
        }

        ArrayList<Employee> loaded = FileManager.load(file.getPath());

        assertEquals(2, loaded.size());
        assertTrue(loaded.get(0) instanceof Employee);
        assertTrue(loaded.get(1) instanceof Manager);
    }

    /**
     * Відсутній файл дає порожній список без помилки
     */
    @Test
    void shouldReturnEmptyListWhenFileMissing() {
        String fileName = new File(tempDir, "missing.txt").getPath();

        assertTrue(FileManager.load(fileName).isEmpty());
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
     * Неправильна кількість полів викликає виняток
     */
    @Test
    void shouldThrowExceptionWhenWrongFieldCount() {
        assertThrows(IllegalArgumentException.class, () -> {
            FileManager.parseLine("Manager;Олег;MANAGER;50000.0;10;40;oleg@gmail.com;24");
        });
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