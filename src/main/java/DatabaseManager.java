import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Properties;

public class DatabaseManager {
    private static final String INSERT_SQL = "INSERT INTO employees "
            + "(employee_type, full_name, position, salary, experience, age, email, quantity, "
            + "contract_months, customer, vacation_days, annual_bonus, "
            + "university, stipend, team_size, bonus_per_member) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private final String url;
    private final String user;
    private final String password;

    public DatabaseManager(String url, String user, String password) {
        this.url = checkValue(url, "db.url");
        this.user = checkValue(user, "db.user");
        if (password == null) {
            throw new IllegalArgumentException("Не задано параметр db.password");
        }
        this.password = password;
    }

    public static DatabaseManager fromFile(String fileName) throws IOException {
        Properties properties = new Properties();

        try (InputStream input = new FileInputStream(fileName)) {
            properties.load(input);
        }

        return new DatabaseManager(properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.password"));
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public void insertEmployee(Employee employee, int quantity) throws SQLException {
        if (employee == null) {
            throw new IllegalArgumentException("Працівник не може бути порожнім");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Кількість повинна бути більшою за нуль");
        }

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            statement.setString(1, employee.getClass().getSimpleName());
            statement.setString(2, employee.getFullName());
            statement.setString(3, employee.getPosition().name());
            statement.setDouble(4, employee.getSalary());
            statement.setInt(5, employee.getExperience());
            statement.setInt(6, employee.getAge());
            statement.setString(7, employee.getEmail());
            statement.setInt(8, quantity);

            for (int i = 9; i <= 16; i++) {
                statement.setNull(i, Types.NULL);
            }

            if (employee instanceof ContractEmployee) {
                ContractEmployee contract = (ContractEmployee) employee;
                statement.setInt(9, contract.getContractMonths());
                statement.setString(10, contract.getCompany());
            }
            if (employee instanceof FullTimeEmployee) {
                FullTimeEmployee fullTime = (FullTimeEmployee) employee;
                statement.setInt(11, fullTime.getVacationDays());
                statement.setDouble(12, fullTime.getAnnualBonus());
            }
            if (employee instanceof Intern) {
                Intern intern = (Intern) employee;
                statement.setString(13, intern.getUniversity());
                statement.setDouble(14, intern.getStipend());
            }
            if (employee instanceof Manager) {
                Manager manager = (Manager) employee;
                statement.setInt(15, manager.getTeamSize());
                statement.setDouble(16, manager.getBonusPerMember());
            }

            statement.executeUpdate();
        }
    }

    private static String checkValue(String value, String key) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Не задано параметр " + key);
        }
        return value.trim();
    }
}