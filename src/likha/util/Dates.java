package likha.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Dates {
    private static final DateTimeFormatter STORAGE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter WEEKDAY = DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH);

    private Dates() {
    }

    public static String todayStorage() {
        return LocalDate.now().format(STORAGE);
    }

    public static String displayToday() {
        return LocalDate.now().format(DISPLAY);
    }

    public static String weekdayToday() {
        return LocalDate.now().format(WEEKDAY);
    }
}
