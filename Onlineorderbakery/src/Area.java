/** Area: one delivery area of Islamabad (for example F-7 or Blue Area). */
public class Area {

    public String name;
    public String zone;
    public double charges;     // delivery charges in Rs.
    public boolean delivers;   // false = the bakery does not deliver here

    public Area(String name, String zone, double charges, boolean delivers) {
        this.name = name;
        this.zone = zone;
        this.charges = charges;
        this.delivers = delivers;
    }
}
