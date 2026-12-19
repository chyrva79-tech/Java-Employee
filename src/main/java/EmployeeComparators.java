import java.util.Comparator;

public class EmployeeComparators {

    private EmployeeComparators() {
    }

    public static Comparator<Employee> byName() {
        return (o1, o2) -> o1.compareTo(o2);
    }

    public static Comparator<Employee> bySalary() {
        return (o1, o2) -> {
            int result = Double.compare(o1.getSalary(), o2.getSalary());
            if (result != 0) {
                return result;
            }
            return o1.compareTo(o2);
        };
    }

    public static Comparator<Employee> byExperienceDesc() {
        return (o1, o2) -> {
            int result = Integer.compare(o2.getExperience(), o1.getExperience());
            if (result != 0) {
                return result;
            }
            return o1.compareTo(o2);
        };
    }

    public static Comparator<Employee> byType() {
        return (o1, o2) -> {
            int result = o1.getTypeName().compareTo(o2.getTypeName());
            if (result != 0) {
                return result;
            }
            return o1.compareTo(o2);
        };
    }
}