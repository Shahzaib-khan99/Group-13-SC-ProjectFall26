import java.math.BigDecimal;
import java.math.RoundingMode;

public class Payment {
    public enum Status {
        SUCCESSFUL, FAILED, PENDING
    }

    private final String paymentId;
    private final String orderId;
    private final String method;
    private final String maskedDetails;
    private final BigDecimal amount;
    private final Status status;
    private final String receiptNumber;
    private final Salesman salesman;

    public Payment(String paymentId, String orderId, String method, String maskedDetails,
            double amount, Status status, String receiptNumber, Salesman salesman) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID is required for payment.");
        }
        if (method == null || method.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method is required.");
        }
        if (!Double.isFinite(amount) || amount < 0) {
            throw new IllegalArgumentException("Payment amount cannot be negative.");
        }
        this.paymentId = paymentId == null ? "" : paymentId.trim();
        this.orderId = orderId.trim();
        this.method = method.trim();
        this.maskedDetails = maskedDetails == null ? "" : maskedDetails.trim();
        this.amount = BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
        this.status = status == null ? Status.PENDING : status;
        this.receiptNumber = receiptNumber == null ? "" : receiptNumber.trim();
        this.salesman = salesman;
    }

    public static Payment successful(String paymentId, String orderId, String method,
            String maskedDetails, double amount, String receiptNumber, Salesman salesman) {
        return new Payment(paymentId, orderId, method, maskedDetails, amount,
                Status.SUCCESSFUL, receiptNumber, salesman);
    }

    public static Payment failed(String paymentId, String orderId, String method,
            String maskedDetails, double amount) {
        return new Payment(paymentId, orderId, method, maskedDetails, amount,
                Status.FAILED, "", null);
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getMethod() {
        return method;
    }

    public String getMaskedDetails() {
        return maskedDetails;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Status getStatus() {
        return status;
    }

    public String getStatusText() {
        return status == Status.SUCCESSFUL ? "Successful" : status == Status.FAILED ? "Failed" : "Pending";
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public Salesman getSalesman() {
        return salesman;
    }

    public boolean isSuccessful() {
        return status == Status.SUCCESSFUL;
    }
}
