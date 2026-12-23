public class Item {
    public String category;
    public String name;
    public String description;
    public double price;
    public boolean available;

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
