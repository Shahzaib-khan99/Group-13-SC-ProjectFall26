import java.io.File;
import java.nio.file.Files;

public class ScreenBlackBoxTestSuite {
    public static void main(String[] args) throws Exception {
        File isolatedData = Files.createTempDirectory("online-bakery-black-box-").toFile();
        System.setProperty("bakery.data.dir", isolatedData.getAbsolutePath());
        run("MySQL Configuration", DatabaseConfigBlackBoxTest::run);
        System.setProperty("bakery.db.disable", "true");
        Database.open();
        run("Login Screen", LoginScreenBlackBoxTest::run);
        run("Sign Up Screen", SignUpScreenBlackBoxTest::run);
        run("Home Screen", HomeScreenBlackBoxTest::run);
        run("View Categories and Items Screen", ViewCategoriesItemsScreenBlackBoxTest::run);
        run("Select Items Screen", SelectItemsScreenBlackBoxTest::run);
        run("Select Delivery Area Screen", SelectDeliveryAreaScreenBlackBoxTest::run);
        run("Place Order Screen", PlaceOrderScreenBlackBoxTest::run);
        run("Book Order Screen", BookOrderScreenBlackBoxTest::run);
        run("Payment Screen", PaymentScreenBlackBoxTest::run);
        run("Deliver Order Screen", DeliverOrderScreenBlackBoxTest::run);
        run("Admin Home Screen", AdminHomeScreenBlackBoxTest::run);
        run("Admin Categories Screen", AdminCategoriesScreenBlackBoxTest::run);
        run("Admin Items Screen", AdminItemsScreenBlackBoxTest::run);
        System.out.println("PASS: all 13 screen-level black-box test groups completed.");
        deleteRecursively(isolatedData);
    }

    private static void run(String name, Runnable test) {
        test.run();
        System.out.println("PASS: " + name);
    }

    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }
}
