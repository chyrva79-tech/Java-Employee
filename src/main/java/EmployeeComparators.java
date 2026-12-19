import java.util.Comparator;

public class EmployeeComparators {

    private EmployeeComparators() {
    }

    public static Comparator<Employee> byName() {
        return new Comparator<Employee>() {
            @Override
            public int compare(Employee o1, Employee o2) {
                return o1.compareTo(o2);
            }
        };
    }

    public static Comparator<Employee> bySalary() {
        return new Comparator<Employee>() {
            @Override
            public int compare(Employee o1, Employee o2) {
                int result = Double.compare(o1.getSalary(), o2.getSalary());
                if (result != 0) {
                    return result;
                }
                return o1.compareTo(o2);
            }
        };
    }

    public static Comparator<Employee> byExperienceDesc() {
        return new Comparator<Employee>() {
            @Override
            public int compare(Employee o1, Employee o2) {
                int result = Integer.compare(o2.getExperience(), o1.getExperience());
                if (result != 0) {
                    return result;
                }
                return o1.compareTo(o2);
            }
        };
    }

    public static Comparator<Employee> byType() {
        return new Comparator<Employee>() {
            @Override
            public int compare(Employee o1, Employee o2) {
                int result = o1.getTypeName().compareTo(o2.getTypeName());
                if (result != 0) {
                    return result;
                }
                return o1.compareTo(o2);
            }
        };
    }
}