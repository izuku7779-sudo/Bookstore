import java.text.SimpleDateFormat;

public final class ReservationSlip {
    private static final int W = 40;

    private ReservationSlip() { }

    public static String build(Reservation r) {
        String dbl = "=".repeat(W), sgl = "-".repeat(W);
        StringBuilder sb = new StringBuilder();
        sb.append(dbl).append("\n");
        sb.append(center("KUWENTO BOOKS")).append("\n");
        sb.append(center("RESERVATION SLIP")).append("\n");
        sb.append(dbl).append("\n");
        sb.append(" Reservation : ").append(r.getCode()).append("\n");
        sb.append(" Customer    : ").append(Theme.shorten(r.getCustomerName(), 24)).append("\n");
        sb.append(" Contact     : ").append(r.getPhone() == null || r.getPhone().isEmpty() ? "-" : r.getPhone()).append("\n");
        sb.append(" Reserved on : ").append(new SimpleDateFormat("MMM dd, yyyy  hh:mm a").format(r.getCreatedAt())).append("\n");
        sb.append(" Pickup date : ").append(r.getPickupText()).append("\n");
        sb.append(" Status      : ").append(r.getStatusText()).append("\n");
        sb.append(sgl).append("\n");
        for (SaleLine l : r.getLines()) {
            sb.append(String.format(" %d x %s%n", l.getQuantity(), Theme.shorten(l.getTitle(), 30)));
            sb.append(String.format("%-" + (W - 13) + "s%12s%n", "      @ " + money(l.getUnitPrice()), money(l.getAmount())));
        }
        sb.append(sgl).append("\n");
        sb.append(String.format(" %-" + (W - 14) + "s%12s%n", "TOTAL (pay at pickup)", money(r.getTotal())));
        sb.append(dbl).append("\n");
        sb.append(center("NOT AN OFFICIAL RECEIPT")).append("\n");
        sb.append(center("Please hand this slip to the cashier.")).append("\n");
        sb.append(center("The cashier will take your payment")).append("\n");
        sb.append(center("and issue your official receipt.")).append("\n");
        sb.append(sgl).append("\n");
        sb.append(center("Senior / PWD / student discounts are")).append("\n");
        sb.append(center("applied by the cashier with a valid ID.")).append("\n");
        sb.append(dbl).append("\n");
        return sb.toString();
    }

    private static String money(double v) { return String.format("%,.2f", v); }

    private static String center(String s) {
        return " ".repeat(Math.max(0, (W - s.length()) / 2)) + s;
    }
}
