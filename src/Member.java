// Member.java
import java.util.Objects;

public abstract class Member {
    protected String id;
    protected String firstName;
    protected String lastName;
    protected int age;
    protected double baseFee;
    protected int performanceRating; // 0-100

    public Member(String id, String firstName, String lastName, int age, double baseFee, int performanceRating) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.baseFee = baseFee;
        this.performanceRating = performanceRating;
    }

    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public int getAge() { return age; }
    public double getBaseFee() { return baseFee; }
    public int getPerformanceRating() { return performanceRating; }

    public void setFirstName(String fn) { this.firstName = fn; }
    public void setLastName(String ln) { this.lastName = ln; }
    public void setAge(int a) { this.age = a; }
    public void setBaseFee(double fee) { this.baseFee = fee; }
    public void setPerformanceRating(int r) { this.performanceRating = r; }

    public abstract double calculateMonthlyFee();
    public abstract String getMemberType();

    public String toCSV() {
        // ID,FirstName,LastName,Age,Type,BaseFee,PerformanceRating,TrainerFlag
        return String.format("%s,%s,%s,%d,%s,%.2f,%d", id, firstName, lastName, age, getMemberType(), baseFee, performanceRating);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return String.format("ID: %s | Name: %s %s | Age: %d | Type: %s | BaseFee: %.2f | Performance: %d | CalculatedFee: %.2f",
                id, firstName, lastName, age, getMemberType(), baseFee, performanceRating, calculateMonthlyFee());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member)) return false;
        Member m = (Member) o;
        return Objects.equals(id, m.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
