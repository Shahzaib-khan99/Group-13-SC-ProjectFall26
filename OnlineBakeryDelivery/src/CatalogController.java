import java.util.ArrayList;

public class CatalogController {
    public static ArrayList<Item> filterItems(String search, String category, int availability, int priceRange) {
        Database.open();
        String value = search == null ? "" : search.trim();
        if (Checks.search(value) != null) {
            return new ArrayList<Item>();
        }
        ArrayList<Item> result = new ArrayList<Item>();
        for (Item item : BakeryData.ITEMS) {
            if (category != null && !category.isEmpty() && !item.category.equalsIgnoreCase(category)) {
                continue;
            }
            if (!item.name.toLowerCase().contains(value.toLowerCase())) {
                continue;
            }
            if (availability == 1 && !item.available) {
                continue;
            }
            if (availability == 2 && item.available) {
                continue;
            }
            if (priceRange == 1 && item.price >= 300) {
                continue;
            }
            if (priceRange == 2 && (item.price < 300 || item.price > 500)) {
                continue;
            }
            if (priceRange == 3 && item.price <= 500) {
                continue;
            }
            result.add(item);
        }
        return result;
    }

    public static ArrayList<Item> availableItems(String category) {
        return filterItems("", category, 1, 0);
    }
}
