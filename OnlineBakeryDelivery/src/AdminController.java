import java.util.ArrayList;

public class AdminController {
    public static int countItemsOf(String category) {
        Database.open();
        String[] row = findCategory(category);
        if (row == null) {
            return 0;
        }
        return Database.items.findAll("category_id", row[0]).size();
    }

    public static String addCategory(String name) {
        Database.open();
        requireAdmin();
        String clean = name == null ? "" : name.trim();
        String error = Checks.categoryName(clean);
        if (error != null) {
            return error;
        }
        if (findCategory(clean) != null) {
            return "This category already exists.";
        }
        Database.categories.insert(clean);
        Database.loadMenu();
        return null;
    }

    public static String renameCategory(String oldName, String newName) {
        Database.open();
        requireAdmin();
        String[] row = findCategory(oldName);
        if (row == null) {
            return "The category was not found.";
        }
        String clean = newName == null ? "" : newName.trim();
        String error = Checks.categoryName(clean);
        if (error != null) {
            return error;
        }
        String[] other = findCategory(clean);
        if (other != null && !other[0].equals(row[0])) {
            return "Another category already has this name.";
        }
        Database.categories.update(Integer.parseInt(row[0]), "category_name", clean);
        Database.loadMenu();
        return null;
    }

    public static String deleteCategory(String name) {
        Database.open();
        requireAdmin();
        String[] row = findCategory(name);
        if (row == null) {
            return "The category was not found.";
        }
        ArrayList<String[]> itemRows = Database.items.findAll("category_id", row[0]);
        for (int i = 0; i < itemRows.size(); i++) {
            Database.items.delete(Integer.parseInt(itemRows.get(i)[0]));
        }
        Database.categories.delete(Integer.parseInt(row[0]));
        Database.loadMenu();
        return null;
    }

    public static String addItem(String category, String name, String description, double price, boolean available) {
        Database.open();
        requireAdmin();
        String[] categoryRow = findCategory(category);
        if (categoryRow == null) {
            return "Please choose a category.";
        }
        String cleanName = name == null ? "" : name.trim();
        String cleanDescription = description == null ? "" : description.trim();
        String error = Checks.itemName(cleanName);
        if (error == null) {
            error = Checks.description(cleanDescription);
        }
        if (error == null && (!Double.isFinite(price) || price <= 0)) {
            error = "Price must be more than 0.";
        }
        if (error != null) {
            return error;
        }
        if (findItem(cleanName) != null) {
            return "An item with this name already exists.";
        }
        Database.items.insert(categoryRow[0], cleanName, cleanDescription, String.valueOf(price), available ? "Y" : "N");
        Database.loadMenu();
        return null;
    }

    public static String updateItem(String oldName, String category, String name, String description,
            double price, boolean available) {
        Database.open();
        requireAdmin();
        String[] row = findItem(oldName);
        if (row == null) {
            return "The item was not found.";
        }
        String[] categoryRow = findCategory(category);
        if (categoryRow == null) {
            return "Please choose a category.";
        }
        String cleanName = name == null ? "" : name.trim();
        String cleanDescription = description == null ? "" : description.trim();
        String error = Checks.itemName(cleanName);
        if (error == null) {
            error = Checks.description(cleanDescription);
        }
        if (error == null && (!Double.isFinite(price) || price <= 0)) {
            error = "Price must be more than 0.";
        }
        if (error != null) {
            return error;
        }
        String[] other = findItem(cleanName);
        if (other != null && !other[0].equals(row[0])) {
            return "Another item already has this name.";
        }
        int id = Integer.parseInt(row[0]);
        Database.items.update(id, "category_id", categoryRow[0]);
        Database.items.update(id, "item_name", cleanName);
        Database.items.update(id, "description", cleanDescription);
        Database.items.update(id, "price", String.valueOf(price));
        Database.items.update(id, "available", available ? "Y" : "N");
        Database.loadMenu();
        return null;
    }

    public static String deleteItem(String name) {
        Database.open();
        requireAdmin();
        String[] row = findItem(name);
        if (row == null) {
            return "The item was not found.";
        }
        Database.items.delete(Integer.parseInt(row[0]));
        Database.loadMenu();
        return null;
    }

    public static int countCustomers() {
        Database.open();
        return Database.users.count();
    }

    public static int countAdmins() {
        Database.open();
        return Database.admins.count();
    }

    public static int countOrders() {
        Database.open();
        return Database.orders.count();
    }

    private static String[] findCategory(String name) {
        if (name == null) {
            return null;
        }
        ArrayList<String[]> rows = Database.categories.all();
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i)[1].equalsIgnoreCase(name.trim())) {
                return rows.get(i);
            }
        }
        return null;
    }

    private static String[] findItem(String name) {
        if (name == null) {
            return null;
        }
        ArrayList<String[]> rows = Database.items.all();
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i)[2].equalsIgnoreCase(name.trim())) {
                return rows.get(i);
            }
        }
        return null;
    }

    private static void requireAdmin() {
        if (!Session.loggedIn || !Session.admin) {
            throw new SecurityException("Administrator access is required for this operation.");
        }
    }
}
