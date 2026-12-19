import java.util.Objects;

public class Intern extends ContractEmployee {
    private static final int MAX_UNIVERSITY_LENGTH = 100;

    private String university;
    private double stipend;

    public Intern(String fullName, Position position, double salary,
                  int experience, int age, String email,
                  int contractMonths, String company,
                  String university, double stipend) {
        super(fullName, position, salary, experience, age, email,
                contractMonths, company);
        setUniversity(university);
        setStipend(stipend);
    }

    public Intern(Intern other) {
        super(other);
        setUniversity(other.university);
        setStipend(other.stipend);
    }

    public String getUniversity() {
        return university;
    }

    public void setUniversity(String university) {
        if (university == null || university.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва університету не може бути порожньою");
        }
        if (university.trim().length() > MAX_UNIVERSITY_LENGTH) {
            throw new IllegalArgumentException("Назва університету не може бути довшою за "
                    + MAX_UNIVERSITY_LENGTH + " символів");
        }
        this.university = university.trim();
    }

    public double getStipend() {
        return stipend;
    }

    public void setStipend(double stipend) {
        if (!Double.isFinite(stipend) || stipend < 0) {
            throw new IllegalArgumentException("Стипендія не може бути від'ємною");
        }
        this.stipend = stipend;
    }

    @Override
    public String getTypeName() {
        return "Стажер";
    }

    @Override
    public double calculateAnnualIncome() {
        return super.calculateAnnualIncome()
                + stipend * Math.min(getContractMonths(), 12);
    }

    @Override
    public Employee copy() {
        return new Intern(this);
    }

    @Override
    public String toFileString() {
        return super.toFileString() + ";" + clean(university) + ";" + stipend;
    }

    @Override
    public String toString() {
        return "Intern{fullName='" + getFullName()
                + "', position='" + getPosition().getTitle()
                + "', salary=" + getSalary()
                + ", experience=" + getExperience()
                + ", age=" + getAge()
                + ", email='" + getEmail()
                + "', contractMonths=" + getContractMonths()
                + ", company='" + getCompany()
                + "', university='" + university
                + "', stipend=" + stipend
                + ", uuid=" + getUuid() + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        Intern other = (Intern) obj;
        return Objects.equals(university, other.university)
                && Double.compare(stipend, other.stipend) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), university, stipend);
    }
}