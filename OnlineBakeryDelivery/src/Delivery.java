import java.time.LocalDateTime;

public class Delivery {
    private final String orderId;
    private final String address;
    private final String scheduledFor;
    private final String salesmanName;
    private String status;
    private LocalDateTime deliveredAt;

    public Delivery(String orderId, String address, String scheduledFor, String salesmanName) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID is required for delivery.");
        }
        this.orderId = orderId.trim();
        this.address = address == null ? "" : address.trim();
        this.scheduledFor = scheduledFor == null ? "" : scheduledFor.trim();
        this.salesmanName = salesmanName == null ? "Not Assigned" : salesmanName.trim();
        this.status = "Payment Pending";
    }

    public void updateStatus(String newStatus, boolean paymentSuccessful) {
        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery status is required.");
        }
        String value = newStatus.trim();
        boolean paymentPending = "Payment Pending".equalsIgnoreCase(value);
        boolean cancelled = "Cancelled".equalsIgnoreCase(value);
        boolean ready = "Ready for Delivery".equalsIgnoreCase(value);
        boolean pendingDelivery = "Pending Delivery".equalsIgnoreCase(value);
        boolean delivered = "Delivered".equalsIgnoreCase(value);
        if (!paymentPending && !cancelled && !ready && !pendingDelivery && !delivered) {
            throw new IllegalArgumentException("Unsupported delivery status.");
        }
        if (!paymentSuccessful && !paymentPending && !cancelled) {
            throw new IllegalStateException("Payment must be successful before delivery can proceed.");
        }
        if (isDelivered() && !delivered) {
            throw new IllegalStateException("A delivered order cannot be changed again.");
        }
        if ("Delivered".equalsIgnoreCase(value) && address.isEmpty()) {
            throw new IllegalStateException("A delivery address is required.");
        }
        status = value;
        if ("Delivered".equalsIgnoreCase(value)) {
            deliveredAt = LocalDateTime.now();
        }
    }

    public String getOrderId() {
        return orderId;
    }

    public String getAddress() {
        return address;
    }

    public String getScheduledFor() {
        return scheduledFor;
    }

    public String getSalesmanName() {
        return salesmanName;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public boolean isDelivered() {
        return "Delivered".equalsIgnoreCase(status);
    }
}
