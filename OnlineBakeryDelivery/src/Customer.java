public class Customer extends Account {
    private final String phone;
    private final String house;
    private final String street;
    private final String city;
    private final boolean nameProvided;

    public Customer(String username, String passwordHash, String fullName) {
        this(username, passwordHash, fullName, "", "", "", "Islamabad");
    }

    public Customer(String username, String passwordHash, String fullName,
            String phone, String house, String street, String city) {
        super(safeUsername(username), passwordHash, safeName(fullName));
        this.nameProvided = fullName != null && !fullName.trim().isEmpty();
        this.phone = clean(phone);
        this.house = clean(house);
        this.street = clean(street);
        this.city = city == null || city.trim().isEmpty() ? "Islamabad" : city.trim();
    }

    private static String safeUsername(String value) {
        return value == null || value.trim().isEmpty() ? "guest" : value.trim();
    }

    private static String safeName(String value) {
        return value == null || value.trim().isEmpty() ? "Guest Customer" : value.trim();
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    public boolean hasName() {
        return nameProvided;
    }

    public String getPhone() {
        return phone;
    }

    public String getHouse() {
        return house;
    }

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        return "House " + house + ", " + street + ", " + city;
    }
}
