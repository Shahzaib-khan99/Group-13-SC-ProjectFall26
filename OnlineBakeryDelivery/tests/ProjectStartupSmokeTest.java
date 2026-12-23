import javax.swing.ImageIcon;

public class ProjectStartupSmokeTest {
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) {
        Database.open();

        check(Database.users.count() > 0, "Customer accounts were not loaded.");
        check(Database.admins.count() > 0, "Admin accounts were not loaded.");
        check(Database.categories.count() > 0, "Bakery categories were not loaded.");
        check(Database.items.count() > 0, "Bakery items were not loaded.");
        check(Database.areas.count() > 0, "Delivery areas were not loaded.");
        check(UI.logoImage() != null, "The bakery logo image could not be loaded.");
        check(UI.officialLogoImage() != null, "The official bakery logo could not be loaded.");

        for (int i = 0; i < BakeryData.CATEGORIES.size(); i++) {
            ImageIcon icon = UI.categoryIcon(BakeryData.CATEGORIES.get(i), 32);
            check(icon != null, "Missing category image: " + BakeryData.CATEGORIES.get(i));
        }
        for (int i = 0; i < BakeryData.ITEMS.size(); i++) {
            Item item = BakeryData.ITEMS.get(i);
            ImageIcon icon = UI.itemIcon(item.name, 32);
            check(icon != null, "Missing item image: " + item.name);
        }

        check(Session.login("customer", "bakery123"), "Demo customer login failed.");
        Session.logout();
        check(Session.login("admin", "admin123", true), "Demo admin login failed.");
        Session.logout();

        System.out.println("PASS: project folders, database, demo accounts, bakery logos, category images, and item images.");
    }
}
