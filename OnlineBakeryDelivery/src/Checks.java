public class Checks {
    public static String search(String value) {
        if (value.length() > 40 || !value.matches("[\\p{L}\\p{N} '\\-]*")) {
            return "Invalid search. Use letters, numbers or spaces only (maximum 40 characters).";
        }
        return null;
    }

    public static String name(String value) {
        if (value.isEmpty()) {
            return "Customer name is missing. Please enter it.";
        }
        if (!value.matches("[\\p{L} .'\\-]{3,40}") || !value.matches(".*\\p{L}.*\\p{L}.*")) {
            return "Customer name is not correct. Use 3 to 40 letters (example: Ali Khan).";
        }
        return null;
    }

    public static String phone(String value) {
        if (value.isEmpty()) {
            return "Phone number is missing. Please enter it.";
        }
        String digits = value.replaceAll("[\\s-]", "");
        if (!digits.matches("03\\d{9}|\\+923\\d{9}|051\\d{7}")) {
            return "Phone number is not correct. Use 03XX-XXXXXXX (example: 0312-3456789).";
        }
        return null;
    }

    public static String house(String value) {
        if (value.isEmpty()) {
            return "House number is missing. Please enter it.";
        }
        if (!value.matches("[A-Za-z0-9/\\-]{1,10}") || !value.matches(".*\\d.*")) {
            return "House number is not correct. Use digits, letters, - or / (example: 12 or 12-B).";
        }
        return null;
    }

    public static String street(String value) {
        if (value.isEmpty()) {
            return "Street is missing. Please enter it.";
        }
        if (!value.matches("[\\p{L}\\p{N} .'/\\-]{3,40}") || !value.matches(".*\\p{L}.*")) {
            return "Street is not correct. Use 3 to 40 letters, numbers or spaces (example: Street 5).";
        }
        return null;
    }

    public static String city(String value) {
        if (value.isEmpty()) {
            return "City is missing. Please enter it.";
        }
        if (!value.equalsIgnoreCase("Islamabad")) {
            return "City is not correct. The bakery delivers only in Islamabad.";
        }
        return null;
    }

    public static String paymentDetails(String method, String value) {
        if (value.isEmpty()) {
            return "Payment details are missing. Please enter them.";
        }
        String clean = value.replaceAll("[\\s-]", "");
        if (method.equals("Credit Card") || method.equals("Debit Card")) {
            if (!clean.matches("\\d{16}")) {
                return "Card number is not correct. Enter 16 digits (example: 4111 1111 1111 1111).";
            }
        } else if (method.equals("JazzCash") || method.equals("EasyPaisa")) {
            if (!clean.matches("03\\d{9}|\\+923\\d{9}")) {
                return "Mobile account number is not correct. Use 03XX-XXXXXXX (example: 0300-1234567).";
            }
        } else if (method.equals("Bank Transfer")) {
            if (!clean.matches("[A-Za-z0-9]{10,24}")) {
                return "Account number is not correct. Use 10 to 24 letters or digits.";
            }
        }
        return null;
    }

    public static String paymentHint(String method) {
        if (method.equals("Credit Card") || method.equals("Debit Card")) {
            return "Enter your 16 digit card number.";
        } else if (method.equals("JazzCash") || method.equals("EasyPaisa")) {
            return "Enter your mobile account number (03XX-XXXXXXX).";
        } else if (method.equals("Bank Transfer")) {
            return "Enter your bank account number (10 to 24 letters or digits).";
        }
        return "First choose a payment method.";
    }

    public static String username(String value) {
        if (value.isEmpty()) {
            return "Username is missing. Please enter it.";
        }
        if (!value.matches("[A-Za-z0-9_]{3,20}")) {
            return "Username is not correct. Use 3 to 20 letters, numbers or _ (example: customer).";
        }
        return null;
    }

    public static String password(String value) {
        if (value.isEmpty()) {
            return "Password is missing. Please enter it.";
        }
        if (value.length() < 6 || value.length() > 30) {
            return "Password is not correct. It has 6 to 30 characters.";
        }
        return null;
    }

    public static String fullName(String value) {
        if (value.isEmpty()) {
            return "Full name is missing. Please enter it.";
        }
        if (!value.matches("[\\p{L} .'\\-]{3,40}") || !value.matches(".*\\p{L}.*\\p{L}.*")) {
            return "Full name is not correct. Use 3 to 40 letters (example: Ali Khan).";
        }
        return null;
    }

    public static String confirmPassword(String password, String again) {
        if (again.isEmpty()) {
            return "Please enter the password again to confirm it.";
        }
        if (!password.equals(again)) {
            return "The two passwords are not the same.";
        }
        return null;
    }

    public static String categoryName(String value) {
        if (value.isEmpty()) {
            return "Category name is missing. Please enter it.";
        }
        if (!value.matches("[\\p{L}][\\p{L} &'\\-]{1,29}")) {
            return "Category name is not correct. Use 2 to 30 letters (example: Cakes).";
        }
        return null;
    }

    public static String itemName(String value) {
        if (value.isEmpty()) {
            return "Item name is missing. Please enter it.";
        }
        if (!value.matches("[\\p{L}\\p{N} '\\-]{3,40}") || !value.matches(".*\\p{L}.*")) {
            return "Item name is not correct. Use 3 to 40 letters, numbers or spaces (example: Chocolate Cake).";
        }
        return null;
    }

    public static String description(String value) {
        if (value.isEmpty()) {
            return "Description is missing. Please enter it.";
        }
        if (value.length() > 120) {
            return "Description is too long. Use at most 120 characters.";
        }
        return null;
    }

    public static String price(String value) {
        if (value.isEmpty()) {
            return "Price is missing. Please enter it.";
        }
        if (!value.matches("\\d{1,7}(\\.\\d{1,2})?")) {
            return "Price is not correct. Use a number like 250 or 1499.50.";
        }
        if (Double.parseDouble(value) <= 0) {
            return "Price must be more than 0.";
        }
        return null;
    }
}
