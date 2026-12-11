public enum ReservationStatus {
    RESERVED("Reserved"),
    READY("Ready for pickup"),
    PICKED_UP("Picked up"),
    CANCELLED("Cancelled");

    private final String label;
    ReservationStatus(String label) { this.label = label; }

    public String getLabel() { return label; }
    /** Reserved or Ready: the books are still being held for the customer. */
    public boolean isActive() { return this == RESERVED || this == READY; }

    public static ReservationStatus from(String name) {
        try { return valueOf(name); } catch (Exception e) { return RESERVED; }
    }
}
