import java.util.Objects;

public class ContractEmployee extends Employee {
    private static final int MIN_MONTHS = 1;
    private static final int MAX_MONTHS = 60;
    private static final int MAX_COMPANY_LENGTH = 100;

    private int contractMonths;
    private String company;

    public ContractEmployee(String fullName, Position position, double salary,
                            int experience, int age, String email,
                            int contractMonths, String company) {
        super(fullName, position, salary, experience, age, email);
        setContractMonths(contractMonths);
        setCompany(company);
    }

    public ContractEmployee(ContractEmployee other) {
        super(other);
        setContractMonths(other.contractMonths);
        setCompany(other.company);
    }

    public int getContractMonths() {
        return contractMonths;
    }

    public void setContractMonths(int contractMonths) {
        if (contractMonths < MIN_MONTHS || contractMonths > MAX_MONTHS) {
            throw new IllegalArgumentException("Строк контракту має бути від "
                    + MIN_MONTHS + " до " + MAX_MONTHS + " місяців");
        }
        this.contractMonths = contractMonths;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        if (company == null || company.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва компанії не може бути порожньою");
        }
        if (company.trim().length() > MAX_COMPANY_LENGTH) {
            throw new IllegalArgumentException("Назва компанії не може бути довшою за "
                    + MAX_COMPANY_LENGTH + " символів");
        }
        this.company = company.trim();
    }

    @Override
    public String getTypeName() {
        return "Працівник за контрактом";
    }

    @Override
    public double calculateAnnualIncome() {
        return getSalary() * Math.min(contractMonths, 12);
    }

    @Override
    public Employee copy() {
        return new ContractEmployee(this);
    }

    @Override
    public String toFileString() {
        return super.toFileString() + ";" + contractMonths + ";" + clean(company);
    }

    @Override
    public String toString() {
        return "ContractEmployee{fullName='" + getFullName()
                + "', position='" + getPosition().getTitle()
                + "', salary=" + getSalary()
                + ", experience=" + getExperience()
                + ", age=" + getAge()
                + ", email='" + getEmail()
                + "', contractMonths=" + contractMonths
                + ", company='" + company
                + "', uuid=" + getUuid() + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        ContractEmployee other = (ContractEmployee) obj;
        return contractMonths == other.contractMonths
                && Objects.equals(company, other.company);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), contractMonths, company);
    }
}