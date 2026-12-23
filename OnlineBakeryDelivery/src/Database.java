import java.io.File;
import java.util.ArrayList;

public class Database {
    public static Table users;
    public static Table admins;
    public static Table categories;
    public static Table items;
    public static Table areas;
    public static Table orders;
    public static Table orderItems;
    public static Table payments;
    public static Table deliveries;

    private static boolean opened = false;
    private static File folder = null;
    private static JdbcStore jdbcStore = null;
    private static String connectionMessage = "Local file storage is active.";

    private static final String[][] ADMINS = {
        {"admin", "admin123", "Bakery Admin"}
    };

    private static final String[][] USERS = {
        {"customer", "bakery123", "Ali Khan"},
        {"shahzaib", "cs322lab", "Shahzaib Khan"},
        {"staff", "staff123", "Ahmed Khan"}
    };

    public static synchronized void open() {
        if (opened) {
            return;
        }
        folder = findFolder();
        File configFolder = ProjectPaths.directory("database");
        DatabaseConfig config = DatabaseConfig.load(configFolder == null ? folder : configFolder);
        if (config != null) {
            try {
                jdbcStore = new JdbcStore(config.getUrl(), config.getUsername(), config.getPassword(),
                        ProjectPaths.file("database/schema.sql"));
                connectionMessage = "Connected to MySQL: " + config.getUrl();
            } catch (Exception e) {
                jdbcStore = null;
                connectionMessage = "MySQL connection failed. Local file storage is active. " + e.getMessage();
                System.out.println(connectionMessage);
            }
        }
        try {
            createTables(jdbcStore);
        } catch (RuntimeException e) {
            if (jdbcStore == null) {
                throw e;
            }
            try {
                jdbcStore.close();
            } catch (Exception ignored) {
            }
            jdbcStore = null;
            connectionMessage = "MySQL tables could not be opened. Local file storage is active. " + e.getMessage();
            System.out.println(connectionMessage);
            createTables(null);
        }
        opened = true;
        fillFirstTime();
        loadMenu();
    }

    private static void createTables(JdbcStore store) {
        users = new Table("users", new String[]{"user_id", "username", "password_hash", "full_name"}, folder, store);
        admins = new Table("admins", new String[]{"admin_id", "username", "password_hash", "full_name", "created_at"}, folder, store);
        categories = new Table("categories", new String[]{"category_id", "category_name"}, folder, store);
        items = new Table("items", new String[]{"item_id", "category_id", "item_name", "description", "price", "available"}, folder, store);
        areas = new Table("areas", new String[]{"area_id", "area_name", "zone", "delivery_charge", "served"}, folder, store);
        orders = new Table("orders", new String[]{"order_id", "order_no", "username", "customer_name", "phone", "house",
            "street", "city", "area", "order_type", "order_status", "delivery_when", "items_total",
            "delivery_charges", "discount", "final_amount", "created_at"}, folder, store);
        orderItems = new Table("order_items", new String[]{"order_item_id", "order_id", "item_name", "unit_price", "quantity", "subtotal"}, folder, store);
        payments = new Table("payments", new String[]{"payment_id", "payment_no", "order_id", "method", "details",
            "amount", "status", "receipt_no", "salesman", "paid_at"}, folder, store);
        deliveries = new Table("deliveries", new String[]{"delivery_id", "order_id", "delivery_status", "changed_at"}, folder, store);
    }

    public static File folder() {
        return folder;
    }

    public static boolean isJdbcConnected() {
        return jdbcStore != null && jdbcStore.isConnected();
    }

    public static String storageMode() {
        return isJdbcConnected() ? "MySQL" : "Local File";
    }

    public static String connectionMessage() {
        return connectionMessage;
    }

    public static void beginTransaction() {
        if (jdbcStore != null) {
            jdbcStore.beginTransaction();
        }
    }

    public static void commitTransaction() {
        if (jdbcStore != null) {
            jdbcStore.commitTransaction();
        }
    }

    public static void rollbackTransaction() {
        if (jdbcStore != null) {
            jdbcStore.rollbackTransaction();
            users.refresh();
            admins.refresh();
            categories.refresh();
            items.refresh();
            areas.refresh();
            orders.refresh();
            orderItems.refresh();
            payments.refresh();
            deliveries.refresh();
            loadMenu();
        }
    }

    private static File findFolder() {
        String configured = System.getProperty("bakery.data.dir");
        if (configured != null && !configured.trim().isEmpty()) {
            File custom = new File(configured.trim()).getAbsoluteFile();
            if (custom.isDirectory() || custom.mkdirs()) {
                return custom;
            }
        }
        File projectDatabase = ProjectPaths.directory("database");
        if (projectDatabase != null) {
            return projectDatabase;
        }
        File dir = new File("database");
        if (dir.isDirectory() || (dir.mkdirs() && dir.canWrite())) {
            return dir;
        }
        System.out.println("The database folder could not be found or created. Data changes will not be saved.");
        return null;
    }

    private static void fillFirstTime() {
        if (users.count() == 0) {
            users.setAutoSave(false);
            for (int i = 0; i < USERS.length; i++) {
                users.insert(USERS[i][0], OrderController.hash(USERS[i][1]), USERS[i][2]);
            }
            users.save();
            users.setAutoSave(true);
        }
        if (admins.count() == 0) {
            admins.setAutoSave(false);
            for (int i = 0; i < ADMINS.length; i++) {
                admins.insert(ADMINS[i][0], OrderController.hash(ADMINS[i][1]), ADMINS[i][2], OrderController.now());
            }
            admins.save();
            admins.setAutoSave(true);
        }
        if (categories.count() == 0) {
            categories.setAutoSave(false);
            for (int i = 0; i < BakeryData.DEFAULT_CATEGORIES.length; i++) {
                categories.insert(BakeryData.DEFAULT_CATEGORIES[i]);
            }
            categories.save();
            categories.setAutoSave(true);
        }
        if (items.count() == 0) {
            items.setAutoSave(false);
            for (int i = 0; i < BakeryData.ITEMS.size(); i++) {
                Item item = BakeryData.ITEMS.get(i);
                String[] category = categories.findFirst("category_name", item.category);
                if (category != null) {
                    items.insert(category[0], item.name, item.description, String.valueOf(item.price), item.available ? "Y" : "N");
                }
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

    public static void loadMenu() {
        Database.openIfNeeded();
        BakeryData.CATEGORIES.clear();
        ArrayList<String[]> categoryRows = categories.all();
        for (int i = 0; i < categoryRows.size(); i++) {
            BakeryData.CATEGORIES.add(categoryRows.get(i)[1]);
        }
        BakeryData.ITEMS.clear();
        ArrayList<String[]> itemRows = items.all();
        for (int i = 0; i < itemRows.size(); i++) {
            String[] row = itemRows.get(i);
            String[] category = categories.findById(Integer.parseInt(row[1]));
            if (category == null) {
                continue;
            }
            BakeryData.ITEMS.add(new Item(category[1], row[2], row[3], Double.parseDouble(row[4]), row[5].equals("Y")));
        }
        BakeryData.AREAS.clear();
        ArrayList<String[]> areaRows = areas.all();
        for (int i = 0; i < areaRows.size(); i++) {
            String[] row = areaRows.get(i);
            BakeryData.AREAS.add(new Area(row[1], row[2], Double.parseDouble(row[3]), row[4].equals("Y")));
        }
    }

    private static void openIfNeeded() {
        if (!opened) {
            open();
        }
    }
}
