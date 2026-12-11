public class NoDiscount extends Discount {
    @Override public String getName() { return "No discount"; }
    @Override public double getRate() { return 0.0; }
}
