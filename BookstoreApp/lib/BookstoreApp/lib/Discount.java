/** ABSTRACTION + POLYMORPHISM: every customer type has its own discount rate. */
public abstract class Discount {
    public abstract String getName();
    public abstract double getRate();

    public double computeAmount(double subtotal) {
        return Math.round(subtotal * getRate() * 100.0) / 100.0;
    }

    public static Discount[] all() {
        return new Discount[]{new NoDiscount(), new SeniorDiscount(), new PwdDiscount(), new StudentDiscount()};
    }

    @Override public String toString() { return getName(); }   
}
