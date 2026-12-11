public class PwdDiscount extends Discount {
    @Override public String getName() { return "PWD (20%)"; }
    @Override public double getRate() { return 0.20; }
}
