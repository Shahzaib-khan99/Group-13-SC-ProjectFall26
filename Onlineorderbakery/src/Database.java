import java.io.File;
import java.util.ArrayList;

/**
 * Database: the 8 tables of the Online Bakery system.
 * They are saved in the folder "database" (next to "src" and "images"), so the program
 * needs no database server. The same tables are written as SQL in database/schema.sql.
 *
 *   users        - people who can log in
 *   categories   - Cakes, Cupcakes ...
 *   items        - the bakery items (every item belongs to a category)
 *   areas        - delivery areas with delivery charges
 *   orders       - one row for every placed or booked order
 *   order_items  - the items of an order (every row belongs to an order)
 *   payments     - payment of an order (successful or failed)
 *   deliveries   - history of the delivery status of an order
 *
 * The first time the program runs the tables users, categories, items and areas are filled
 * with the data of BakeryData. After that the menu is always read from the tables.
 */
public class Database {

    public static Table users;
    public static Table categories;
    public static Table items;
    public static Table areas;
    public static Table orders;
    public static Table orderItems;
    public static Table payments;
    public static Table deliveries;

    private static boolean opened = false;
    private static File folder = null;

    // username, password, full name  (the password is saved as a hash)
    private static final String[][] USERS = {
        {"customer", "bakery123", "Ali Khan"},
        {"shahzaib", "cs322lab", "Shahzaib Khan"},
        {"staff", "staff123", "Ahmed Khan"}
    };

    /** Opens (or creates) all tables. It is safe to call it many times. */
    public static void open() {
        if (opened) {
            return;
        }
        opened = true;
        folder = findFolder();

        users = new Table("users", new String[]{"user_id", "username", "password_hash", "full_name"}, folder);
        categories = new Table("categories", new String[]{"category_id", "category_name"}, folder);
        items = new Table("items", new String[]{"item_id", "category_id", "item_name", "description", "price", "available"}, folder);
        areas = new Table("areas", new String[]{"area_id", "area_name", "zone", "delivery_charge", "served"}, folder);
        orders = new Table("orders", new String[]{"order_id", "order_no", "username", "customer_name", "phone", "house",
            "street", "city", "area", "order_type", "order_status", "delivery_when", "items_total",
            "delivery_charges", "discount", "final_amount", "created_at"}, folder);
        orderItems = new Table("order_items", new String[]{"order_item_id", "order_id", "item_name", "unit_price", "quantity", "subtotal"}, folder);
        payments = new Table("payments", new String[]{"payment_id", "payment_no", "order_id", "method", "details",
            "amount", "status", "receipt_no", "salesman", "paid_at"}, folder);
        deliveries = new Table("deliveries", new String[]{"delivery_id", "order_id", "delivery_status", "changed_at"}, folder);

        fillFirstTime();
        loadMenu();
    }

    /** The folder of the tables (null = the tables live only in memory). */
    public static File folder() {
        return folder;
    }

    /** Looks for the "database" folder like the "images" folder; creates it when it is missing. */
    private static File findFolder() {
        String[] places = {"database", "../database", "../../database"};
        for (int i = 0; i < places.length; i++) {
            File dir = new File(places[i]);
            if (dir.isDirectory()) {
                return dir;
            }
        }
        File dir = new File("database");
        if (dir.mkdirs() && dir.canWrite()) {
            return dir;
        }
        System.out.println("The folder 'database' cannot be used. The data will not be saved after the program is closed.");
        return null;
    }

    // ---------------------------------------------------------------------
    //  First start: fill the tables
    // ---------------------------------------------------------------------

    private static void fillFirstTime() {
        if (users.count() == 0) {
            users.setAutoSave(false);
            for (int i = 0; i < USERS.length; i++) {
                users.insert(USERS[i][0], OrderController.hash(USERS[i][1]), USERS[i][2]);
            }
            users.save();
            users.setAutoSave(true);
        }
        if (categories.count() == 0) {
            categories.setAutoSave(false);
            for (int i = 0; i < BakeryData.CATEGORIES.length; i++) {
                categories.insert(BakeryData.CATEGORIES[i]);
            }
            categories.save();
            categories.setAutoSave(true);
        }
        if (items.count() == 0) {
            items.setAutoSave(false);
            for (int i = 0; i < BakeryData.ITEMS.size(); i++) {
                Item item = BakeryData.ITEMS.get(i);
                String[] category = categories.findFirst("category_name", item.category);
                items.insert(category[0], item.name, item.description, String.valueOf(item.price), item.available ? "Y" : "N");
            }
            items.save();
            items.setAutoSave(true);
        }
        if (areas.count() == 0) {
            areas.setAutoSave(false);
            for (int i = 0; i < BakeryData.AREAS.size(); i++) {
                Area area = BakeryData.AREAS.get(i);
                areas.insert(area.name, area.zone, String.valueOf(area.charges), area.delivers ? "Y" : "N");
            }
            areas.save();
            areas.setAutoSave(true);
        }
    }

    /** The screens read the menu from BakeryData, so the lists there are filled from the tables. */
    private static void loadMenu() {
        BakeryData.ITEMS.clear();
        ArrayList<String[]> itemRows = items.all();
        for (int i = 0; i < itemRows.size(); i++) {
            String[] row = itemRows.get(i);
            String[] category = categories.findById(Integer.parseInt(row[1]));
            BakeryData.ITEMS.add(new Item(category[1], row[2], row[3], Double.parseDouble(row[4]), row[5].equals("Y")));
        }
        BakeryData.AREAS.clear();
        ArrayList<String[]> areaRows = areas.all();
        for (int i = 0; i < areaRows.size(); i++) {
            String[] row = areaRows.get(i);
            BakeryData.AREAS.add(new Area(row[1], row[2], Double.parseDouble(row[3]), row[4].equals("Y")));
        }
    }
}
