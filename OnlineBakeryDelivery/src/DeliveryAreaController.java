public class DeliveryAreaController {
    public static String saveSelection(String areaName, String house, String street) {
        Database.open();
        if (areaName == null || areaName.trim().isEmpty()) {
            return "Please select a delivery area from the list first.";
        }
        Area selected = null;
        for (Area area : BakeryData.AREAS) {
            if (area.name.equalsIgnoreCase(areaName.trim())) {
                selected = area;
                break;
            }
        }
        if (selected == null) {
            return "The selected delivery area was not found.";
        }
        if (!selected.delivers) {
            return "Delivery is not available in " + selected.name + ". Please select another area.";
        }
        String cleanHouse = house == null ? "" : house.trim();
        String cleanStreet = street == null ? "" : street.trim();
        String error = Checks.house(cleanHouse);
        if (error == null) {
            error = Checks.street(cleanStreet);
        }
        if (error != null) {
            return error;
        }
        if (!OrderData.hasItems()) {
            return "Please select at least one bakery item before choosing a delivery area.";
        }
        OrderData.area = selected.name;
        OrderData.house = cleanHouse;
        OrderData.street = cleanStreet;
        OrderData.deliveryCharges = selected.charges;
        return null;
    }
}
