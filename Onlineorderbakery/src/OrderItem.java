/** OrderItem: one line of the customer's order list (item name, price and quantity). */
public class OrderItem {

    public String name;
    public double price;
    public int quantity;

    public OrderItem(String name, double price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    /** price x quantity */
    public double total() {
        return price * quantity;
    }
}
