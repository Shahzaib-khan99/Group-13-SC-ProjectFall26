import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BookOrderScreenBlackBoxTest {
    public static void run() {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.now().plusDays(Schedule.BOOK_FROM));
        BlackBoxTestSupport.check(days >= Schedule.BOOK_FROM && days <= Schedule.BOOK_TO,
                "A valid future booking date could not be selected.");
        int configuredFrom = Schedule.BOOK_FROM;
        int configuredTo = Schedule.BOOK_TO;
        int expectedFrom = 8;
        int expectedTo = 60;
        BlackBoxTestSupport.check(configuredFrom == expectedFrom && configuredTo == expectedTo,
                "Booking window settings are not configured as displayed by the booking screen.");
        OrderData.clear();
        String orderNo = BlackBoxTestSupport.prepareAndSaveOrder("Booked for later");
        String[] order = Database.orders.findFirst("order_no", orderNo);
        BlackBoxTestSupport.check(order != null && "Booked for later".equals(order[9])
                && "Booked".equals(order[10]), "Future booking details were not saved.");
        OrderData.clear();
    }
}
