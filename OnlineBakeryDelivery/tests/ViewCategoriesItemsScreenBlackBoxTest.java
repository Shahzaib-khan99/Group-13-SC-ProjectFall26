import java.util.ArrayList;

public class ViewCategoriesItemsScreenBlackBoxTest {
    public static void run() {
        BlackBoxTestSupport.check(!BakeryData.CATEGORIES.isEmpty(), "No categories are displayed.");
        BlackBoxTestSupport.check(!BakeryData.ITEMS.isEmpty(), "No bakery items are displayed.");
        ArrayList<Item> filtered = CatalogController.filterItems("Chocolate", "Cakes", 1, 3);
        BlackBoxTestSupport.check(!filtered.isEmpty(), "Catalog search and filters did not find available chocolate cakes.");
        for (Item item : filtered) {
            BlackBoxTestSupport.check(item.available && item.category.equals("Cakes")
                    && item.price > 500 && item.name.toLowerCase().contains("chocolate"),
                    "Catalog returned an item outside the selected filters.");
        }
        BlackBoxTestSupport.check(CatalogController.filterItems("%%%", "", 0, 0).isEmpty(),
                "Catalog accepted an invalid search string.");
        BlackBoxTestSupport.check(!CatalogController.filterItems("", "", 2, 0).isEmpty(),
                "Out-of-stock filter did not return any matching item.");
    }
}
