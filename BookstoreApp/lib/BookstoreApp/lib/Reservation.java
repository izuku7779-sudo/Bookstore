import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

public class Reservation {
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy");

    private final int id;
    private final String customerUsername;
    private final String customerName;
    private final String phone;
    private final LocalDate pickupDate;
    private final Date createdAt;
    private ReservationStatus status;
    private final double total;
    private final List<SaleLine> lines;

    public Reservation(int id, String customerUsername, String customerName, String phone, LocalDate pickupDate,
                       Date createdAt, ReservationStatus status, double total, List<SaleLine> lines) {
        this.id = id;
        this.customerUsername = customerUsername;
        this.customerName = customerName;
        this.phone = phone;
        this.pickupDate = pickupDate;
        this.createdAt = createdAt;
        this.status = status;
        this.total = total;
        this.lines = lines;
    }

    public int getId() { return id; }
    public String getCode() { return "R-" + String.format("%04d", id); }
    public String getCustomerUsername() { return customerUsername; }
    public String getCustomerName() { return customerName; }
    public String getPhone() { return phone; }
    public LocalDate getPickupDate() { return pickupDate; }
    public Date getCreatedAt() { return createdAt; }
    public ReservationStatus getStatus() { return status; }
    public double getTotal() { return total; }
    public List<SaleLine> getLines() { return lines; }

    public int getItemCount() {
        int n = 0;
        for (SaleLine l : lines) n += l.getQuantity();
        return n;
    }

    /** The pickup date has passed but the books were never collected. */
    public boolean isOverdue() { return status.isActive() && pickupDate.isBefore(LocalDate.now()); }

    public String getStatusText() { return isOverdue() ? status.getLabel() + " (overdue)" : status.getLabel(); }

    public String getPickupText() { return pickupDate.format(DATE_FORMAT); }

    /** Friendly message shown to the customer. */
    public String getCustomerMessage() {
        switch (status) {
            case RESERVED: return "We are preparing your books. We will mark this Ready for pickup soon.";
            case READY: return "Your books are ready! Show code " + getCode() + " at the counter and pay when you pick them up.";
            case PICKED_UP: return "Picked up. Thank you for shopping at Kuwento Books!";
            default: return "This reservation was cancelled.";
        }
    }

    public String toDetailText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Reservation ").append(getCode()).append("\n");
        sb.append("Status   : ").append(getStatusText()).append("\n");
        sb.append("Customer : ").append(customerName).append("\n");
        sb.append("Contact  : ").append(phone == null || phone.isEmpty() ? "-" : phone).append("\n");
        sb.append("Pickup   : ").append(getPickupText()).append("\n");
        sb.append("Reserved : ").append(new SimpleDateFormat("MMM d, yyyy  hh:mm a").format(createdAt)).append("\n");
        sb.append("-".repeat(40)).append("\n");
        for (SaleLine l : lines) {
            sb.append(String.format("%d x %-24s%11s%n", l.getQuantity(), Theme.shorten(l.getTitle(), 24),
                    String.format("%,.2f", l.getAmount())));
        }
        sb.append("-".repeat(40)).append("\n");
        sb.append(String.format("%-27s%13s%n", "Estimated total", String.format("%,.2f", total)));
        return sb.toString();
    }
}
