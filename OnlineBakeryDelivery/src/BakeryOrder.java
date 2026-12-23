import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BakeryOrder {
    private final String orderId;
    private final Customer customer;
    private final List<OrderItem> items;
    private final Area deliveryArea;
    private final String house;
    private final String street;
    private final String city;
    private final String orderType;
    private String status;
    private final String deliveryWhen;

    public BakeryOrder(String orderId, Customer customer, List<OrderItem> items, Area deliveryArea,
            String house, String street, String city, String orderType, String status, String deliveryWhen) {
        this.orderId = clean(orderId);
        this.customer = customer;
        this.items = new ArrayList<OrderItem>();
        if (items != null) {
            for (OrderItem item : items) {
                if (item != null) {
                    this.items.add(new OrderItem(item.name, item.price, item.quantity));
                }
            }
        }
        this.deliveryArea = deliveryArea;
        this.house = clean(house);
        this.street = clean(street);
        this.city = city == null || city.trim().isEmpty() ? "Islamabad" : city.trim();
        this.orderType = clean(orderType);
        this.status = status == null || status.trim().isEmpty() ? "Draft" : status.trim();
        this.deliveryWhen = clean(deliveryWhen);
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    public String validateForPlacement() {
        if (customer == null || !customer.hasName()) {
            return "Customer name is required.";
        }
        if (customer.getPhone().isEmpty()) {
            return "Customer phone number is required.";
        }
        if (house.isEmpty() || street.isEmpty()) {
            return "House number and street are required.";
        }
        if (!"Islamabad".equalsIgnoreCase(city)) {
            return "The bakery delivers only in Islamabad.";
        }
        if (items.isEmpty()) {
            return "At least one bakery item is required.";
        }
        for (OrderItem item : items) {
            if (item.quantity <= 0 || item.price < 0) {
                return "Order items must have a valid quantity and price.";
            }
        }
        if (deliveryArea == null || !deliveryArea.delivers) {
            return "Please select an available delivery area.";
        }
        if (deliveryWhen.isEmpty()) {
            return "A delivery date and time are required.";
        }
        return null;
    }

    public BigDecimal getItemsSubtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : items) {
            total = total.add(BigDecimal.valueOf(item.price).multiply(BigDecimal.valueOf(item.quantity)));
        }
        return money(total);
    }

    public BigDecimal getDeliveryCharges() {
        return money(BigDecimal.valueOf(deliveryArea == null ? 0 : deliveryArea.charges));
    }

    public BigDecimal getOrderTotal() {
        return money(getItemsSubtotal().add(getDeliveryCharges()));
    }

    public BigDecimal getDiscount() {
        BigDecimal total = getOrderTotal();
        if (total.compareTo(BigDecimal.valueOf(1000)) > 0) {
            return money(total.multiply(new BigDecimal("0.10")));
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getFinalAmount() {
        return money(getOrderTotal().subtract(getDiscount()));
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Area getDeliveryArea() {
        return deliveryArea;
    }

    public String getHouse() {
        return house;
    }

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        String areaName = deliveryArea == null ? "" : deliveryArea.name;
        return "House " + house + ", " + street + ", " + areaName + ", " + city;
    }

    public String getOrderType() {
        return orderType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Order status is required.");
        }
        this.status = status.trim();
    }

    public String getDeliveryWhen() {
        return deliveryWhen;
    }

    public boolean isBookedForLater() {
        return orderType.toLowerCase().contains("book");
    }
}
