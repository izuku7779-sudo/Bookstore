public class SeniorDiscount extends Discount {
    @Override public String getName() { return "Senior Citizen (20%)"; }
    @Override public double getRate() { return 0.20; }
}
