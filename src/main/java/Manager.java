import java.util.Objects;

public class Manager extends FullTimeEmployee {
    private static final int MIN_TEAM_SIZE = 1;
    private static final int MAX_TEAM_SIZE = 100;

    private int teamSize;
    private double bonusPerMember;

    public Manager(String fullName, Position position, double salary,
                   int experience, int age, String email,
                   int vacationDays, double annualBonus,
                   int teamSize, double bonusPerMember) {
        super(fullName, position, salary, experience, age, email,
                vacationDays, annualBonus);
        setTeamSize(teamSize);
        setBonusPerMember(bonusPerMember);
    }

    public Manager(Manager other) {
        super(other);
        setTeamSize(other.teamSize);
        setBonusPerMember(other.bonusPerMember);
    }

    public int getTeamSize() {
        return teamSize;
    }

    public void setTeamSize(int teamSize) {
        if (teamSize < MIN_TEAM_SIZE || teamSize > MAX_TEAM_SIZE) {
            throw new IllegalArgumentException("Кількість підлеглих має бути від "
                    + MIN_TEAM_SIZE + " до " + MAX_TEAM_SIZE);
        }
        this.teamSize = teamSize;
    }

    public double getBonusPerMember() {
        return bonusPerMember;
    }

    public void setBonusPerMember(double bonusPerMember) {
        if (!Double.isFinite(bonusPerMember) || bonusPerMember < 0) {
            throw new IllegalArgumentException("Надбавка не може бути від'ємною");
        }
        this.bonusPerMember = bonusPerMember;
    }

    public double calculateTeamAllowance() {
        return teamSize * bonusPerMember;
    }

    @Override
    public String getTypeName() {
        return "Керівник команди";
    }

    @Override
    public double calculateAnnualIncome() {
        return super.calculateAnnualIncome() + calculateTeamAllowance() * 12;
    }

    @Override
    public Employee copy() {
        return new Manager(this);
    }

    @Override
    public String toFileString() {
        return super.toFileString() + ";" + teamSize + ";" + bonusPerMember;
    }

    @Override
    public String toString() {
        return "Manager{fullName='" + getFullName()
                + "', position='" + getPosition().getTitle()
                + "', salary=" + getSalary()
                + ", experience=" + getExperience()
                + ", age=" + getAge()
                + ", email='" + getEmail()
                + "', vacationDays=" + getVacationDays()
                + ", annualBonus=" + getAnnualBonus()
                + ", teamSize=" + teamSize
                + ", bonusPerMember=" + bonusPerMember
                + ", uuid=" + getUuid() + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        Manager other = (Manager) obj;
        return teamSize == other.teamSize
                && Double.compare(bonusPerMember, other.bonusPerMember) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), teamSize, bonusPerMember);
    }
}