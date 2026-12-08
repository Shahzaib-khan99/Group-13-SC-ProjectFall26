/** Item: one bakery item that is sold on the website (a cake, a cookie ...). */
public class Item {

    public String category;
    public String name;
    public String description;
    public double price;
    public boolean available;   // false = out of stock

    public Item(String category, String name, String description, double price, boolean available) {
        this.category = category;
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
    }

    public String availabilityText() {
        return available ? "Available" : "Out of Stock";
    }
}
