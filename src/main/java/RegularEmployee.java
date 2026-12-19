public class RegularEmployee extends Employee {

    public RegularEmployee(String fullName, Position position, double salary,
                           int experience, int age, String email) {
        super(fullName, position, salary, experience, age, email);
    }

    public RegularEmployee(RegularEmployee other) {
        super(other);
    }

    @Override
    public Employee copy() {
        return new RegularEmployee(this);
    }
}