import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

public class Schedule {
    public static final int OPEN_HOUR = 9;
    public static final int CLOSE_HOUR = 21;
    public static final int LEAD_HOURS = 3;
    public static final int PLACE_DAYS = 7;
    public static final int BOOK_FROM = 8;
    public static final int BOOK_TO = 60;

    public static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH);
    public static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    public static ArrayList<LocalTime> slots(LocalDate day, LocalDateTime earliest) {
        ArrayList<LocalTime> list = new ArrayList<LocalTime>();
        LocalTime time = LocalTime.of(OPEN_HOUR, 0);
        while (!time.isAfter(LocalTime.of(CLOSE_HOUR, 0))) {
            if (!LocalDateTime.of(day, time).isBefore(earliest)) {
                list.add(time);
            }
            time = time.plusMinutes(30);
        }
        return list;
    }

    public static String openingText() {
        return LocalTime.of(OPEN_HOUR, 0).format(CLOCK) + " to " + LocalTime.of(CLOSE_HOUR, 0).format(CLOCK);
    }
}
