public class StudentDiscount extends Discount {
    @Override public String getName() { return "Student (10%)"; }
    @Override public double getRate() { return 0.10; }
}
