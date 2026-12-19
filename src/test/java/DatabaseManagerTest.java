import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

class DatabaseManagerTest {

    @TempDir
    File tempDir;

    private File writeConfig(String text) throws IOException {
        File file = new File(tempDir, "test.properties");
        try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
            writer.write(text);
        }
        return file;
    }

    @Test
    void shouldReadConfigFromFile() throws IOException {
        File file = writeConfig("db.url=jdbc:postgresql://localhost:5432/employee_db\n"
                + "db.user=postgres\n"
                + "db.password=secret\n");

        DatabaseManager database = DatabaseManager.fromFile(file.getPath());

        assertEquals("jdbc:postgresql://localhost:5432/employee_db", database.getUrl());
        assertEquals("postgres", database.getUser());
    }

    @Test
    void shouldThrowWhenConfigFileMissing() {
        String fileName = new File(tempDir, "missing.properties").getPath();

        assertThrows(IOException.class, () -> DatabaseManager.fromFile(fileName));
    }

    @Test
    void shouldThrowWhenRequiredKeyMissing() throws IOException {
        File file = writeConfig("db.url=jdbc:postgresql://localhost:5432/employee_db\n"
                + "db.password=secret\n");

        assertThrows(IllegalArgumentException.class,
                () -> DatabaseManager.fromFile(file.getPath()));
    }

    @Test
    void shouldThrowWhenUrlEmpty() {
        assertThrows(IllegalArgumentException.class,
                () -> new DatabaseManager(" ", "postgres", "secret"));
    }

    @Test
    void shouldThrowSqlExceptionWhenDatabaseUnavailable() {
        DatabaseManager database = new DatabaseManager(
                "jdbc:postgresql://localhost:1/no_database", "postgres", "secret");
        Employee employee = new Employee("Іван Петренко", Position.DEVELOPER, 25000, 3, 30,
                "ivan@gmail.com");

        assertThrows(SQLException.class, () -> database.insertEmployee(employee, 1));
    }

    @Test
    void shouldRejectInvalidInsertArguments() {
        DatabaseManager database = new DatabaseManager(
                "jdbc:postgresql://localhost:1/no_database", "postgres", "secret");
        Employee employee = new Employee("Іван Петренко", Position.DEVELOPER, 25000, 3, 30,
                "ivan@gmail.com");

        assertThrows(IllegalArgumentException.class, () -> database.insertEmployee(null, 1));
        assertThrows(IllegalArgumentException.class, () -> database.insertEmployee(employee, 0));
    }
}