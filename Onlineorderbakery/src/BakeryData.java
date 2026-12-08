import java.util.ArrayList;

/**
 * BakeryData: the fixed information of the bakery (categories, items, delivery areas).
 * There is no database yet, so the screens read this information from here.
 */
public class BakeryData {

    public static final String[] CATEGORIES = {
        "Cakes", "Cupcakes", "Cookies", "Bread", "Pastries", "Donuts", "Biscuits", "Brownies", "Pies"
    };

    public static final ArrayList<Item> ITEMS = new ArrayList<Item>();
    public static final ArrayList<Area> AREAS = new ArrayList<Area>();

    // Item rows: category, name, description, price, available (Y = available, N = out of stock)
    private static final String[][] ITEM_ROWS = {
        {"Cakes", "Chocolate Cake", "Rich chocolate cream delicious cake", "1500", "Y"},
        {"Cakes", "Vanilla Cake", "Soft vanilla birthday cake", "1200", "Y"},
        {"Cakes", "Black Forest Cake", "Chocolate cake with cherries", "1800", "Y"},
        {"Cakes", "Red Velvet Cake", "Red velvet cream cake", "2000", "N"},

        {"Cupcakes", "Chocolate Cupcake", "Chocolate flavoured cupcake", "250", "Y"},
        {"Cupcakes", "Vanilla Cupcake", "Vanilla cream cupcake", "220", "Y"},
        {"Cupcakes", "Strawberry Cupcake", "Strawberry flavoured cupcake", "280", "Y"},
        {"Cupcakes", "Oreo Cupcake", "Oreo cream cupcake", "300", "N"},

        {"Cookies", "Chocolate Cookies", "Chocolate chip cookies", "500", "Y"},
        {"Cookies", "Butter Cookies", "Fresh butter cookies", "400", "Y"},
        {"Cookies", "Almond Cookies", "Cookies with almonds", "550", "Y"},
        {"Cookies", "Coconut Cookies", "Coconut flavoured cookies", "450", "N"},

        {"Bread", "Fresh Bread", "Freshly baked white bread", "200", "Y"},
        {"Bread", "Brown Bread", "Healthy brown bread", "250", "Y"},
        {"Bread", "Garlic Bread", "Bread with garlic flavour", "350", "Y"},
        {"Bread", "Cheese Bread", "Bread filled with cheese", "400", "N"},

        {"Pastries", "Chocolate Pastry", "Chocolate cream pastry", "300", "Y"},
        {"Pastries", "Pineapple Pastry", "Pineapple cream pastry", "280", "Y"},
        {"Pastries", "Black Forest Pastry", "Chocolate and cherry pastry", "350", "Y"},
        {"Pastries", "Strawberry Pastry", "Strawberry cream pastry", "320", "N"},

        {"Donuts", "Chocolate Donut", "Donut with chocolate topping", "180", "Y"},
        {"Donuts", "Glazed Donut", "Classic glazed donut", "150", "Y"},
        {"Donuts", "Strawberry Donut", "Donut with strawberry topping", "200", "Y"},
        {"Donuts", "Cream Donut", "Donut filled with cream", "220", "N"},

        {"Biscuits", "Butter Biscuits", "Crispy butter biscuits", "350", "Y"},
        {"Biscuits", "Jeera Biscuits", "Cumin flavoured biscuits", "300", "Y"},
        {"Biscuits", "Chocolate Biscuits", "Chocolate flavoured biscuits", "400", "Y"},
        {"Biscuits", "Coconut Biscuits", "Coconut flavoured biscuits", "380", "N"},

        {"Brownies", "Chocolate Brownie", "Classic chocolate brownie", "250", "Y"},
        {"Brownies", "Walnut Brownie", "Chocolate brownie with walnuts", "320", "Y"},
        {"Brownies", "Fudge Brownie", "Rich chocolate fudge brownie", "350", "Y"},
        {"Brownies", "Oreo Brownie", "Chocolate brownie with Oreo", "380", "N"}
    };

    // Area rows: zone | delivery charges (Rs.) | Y = bakery delivers, N = does not deliver | area names
    private static final String[] AREA_ROWS = {
        "E Sectors|150|Y|E-7,E-8,E-9,E-10,E-11",
        "E Sectors|250|Y|E-12,E-13,E-14,E-15",
        "E Sectors|0|N|E-16,E-17",
        "F Sectors|100|Y|F-5,F-6,F-7,F-8",
        "F Sectors|150|Y|F-9,F-10,F-11",
        "F Sectors|200|Y|F-12,F-13,F-14,F-15,F-16",
        "F Sectors|0|N|F-17",
        "G Sectors|100|Y|G-5,G-6,G-7,G-8",
        "G Sectors|150|Y|G-9,G-10,G-11",
        "G Sectors|200|Y|G-12,G-13,G-14,G-15,G-16",
        "G Sectors|0|N|G-17",
        "H Sectors|150|Y|H-8,H-9,H-10,H-11",
        "H Sectors|200|Y|H-12,H-13,H-14,H-15,H-16",
        "H Sectors|0|N|H-17",
        "I Sectors|150|Y|I-8,I-9,I-10,I-11",
        "I Sectors|200|Y|I-12,I-13,I-14,I-15,I-16",
        "I Sectors|300|Y|I-17",
        "I Sectors|0|N|I-18",
        "D, C and B Sectors|250|Y|D-12,D-13,D-14,B-17",
        "D, C and B Sectors|300|Y|C-15,C-16",
        "D, C and B Sectors|0|N|D-15,D-16,D-17",
        "Central Islamabad|100|Y|Blue Area,Aabpara,Melody Market,Jinnah Super Market,Super Market,Zero Point,Centaurus Area,Faisal Mosque Area",
        "Central Islamabad|150|Y|Shakarparian",
        "Central Islamabad|0|N|Red Zone,Diplomatic Enclave",
        "Margalla and Northern Areas|200|Y|Saidpur Village,Noorpur Shahan,Daman-e-Koh",
        "Margalla and Northern Areas|250|Y|Shah Allah Ditta",
        "Margalla and Northern Areas|0|N|Pir Sohawa,Margalla Hills National Park",
        "Housing Societies|250|Y|Bani Gala,Park Road,Chak Shahzad,Naval Anchorage,Pakistan Town,Soan Garden,Media Town,PWD Housing Society,Police Foundation,CBR Town,Margalla Town",
        "Housing Societies|300|Y|Bahria Town Phase 1,Bahria Town Phase 2,Bahria Town Phase 3,Bahria Town Phase 4,Bahria Town Phase 5,Bahria Town Phase 6,Bahria Enclave,"
                + "DHA Phase 1,DHA Phase 2,DHA Phase 3,DHA Phase 4,DHA Phase 5,Gulberg Greens,Gulberg Residencia,Kuri Road,Lehtrar Road,Alipur Farms,Top City-1,"
                + "Jinnah Gardens,Park Enclave,Ghauri Town,Shahzad Town,Koral Town,Zaraj Housing Scheme",
        "Housing Societies|350|Y|Mumtaz City",
        "Housing Societies|0|N|Bahria Town Phase 7,Bahria Town Phase 8,DHA Valley",
        "Villages and Outer Areas|250|Y|Tarnol,Golra Sharif",
        "Villages and Outer Areas|300|Y|Tarlai,Humak,Bhara Kahu,Sangjani",
        "Villages and Outer Areas|350|Y|Sihala",
        "Villages and Outer Areas|0|N|Lohi Bher,Taramri,Sohan,Chatta Bakhtawar,Nilore,Thanda Pani"
    };

    // This block runs once and fills the two lists from the rows above.
    static {
        for (int i = 0; i < ITEM_ROWS.length; i++) {
            String[] row = ITEM_ROWS[i];
            ITEMS.add(new Item(row[0], row[1], row[2], Double.parseDouble(row[3]), row[4].equals("Y")));
        }
        for (int i = 0; i < AREA_ROWS.length; i++) {
            String[] parts = AREA_ROWS[i].split("\\|");
            double charges = Double.parseDouble(parts[1]);
            boolean delivers = parts[2].equals("Y");
            String[] names = parts[3].split(",");
            for (int j = 0; j < names.length; j++) {
                AREAS.add(new Area(names[j].trim(), parts[0], charges, delivers));
            }
        }
    }

    /** How many items a category has. */
    public static int countItems(String category) {
        int count = 0;
        for (int i = 0; i < ITEMS.size(); i++) {
            if (category == null || ITEMS.get(i).category.equals(category)) {
                count++;
            }
        }
        return count;
    }

    /** All zone names (without repeating a zone). */
    public static ArrayList<String> zones() {
        ArrayList<String> zones = new ArrayList<String>();
        for (int i = 0; i < AREAS.size(); i++) {
            if (!zones.contains(AREAS.get(i).zone)) {
                zones.add(AREAS.get(i).zone);
            }
        }
        return zones;
    }
}
