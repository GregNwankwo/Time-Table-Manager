import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TimetableManager {

    public static final String[] DAYS = {
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"
    };

    // 1pm - 2pm is the break, so it is not a selectable slot
    public static final String[] SLOTS = {
            "7:00 AM - 8:00 AM",
            "8:00 AM - 9:00 AM",
            "9:00 AM - 10:00 AM",
            "10:00 AM - 11:00 AM",
            "11:00 AM - 12:00 PM",
            "12:00 PM - 1:00 PM",
            "2:00 PM - 3:00 PM",
            "3:00 PM - 4:00 PM",
            "4:00 PM - 5:00 PM",
            "5:00 PM - 6:00 PM"
    };

    // The break row is shown just before this slot index
    public static final int BREAK_BEFORE = 6;
    public static final String BREAK_LABEL = "1:00 PM - 2:00 PM";

    public static final String[] VENUES = {
            "RM1", "RM2", "RM3", "Studio1", "Studio2", "Studio3"
    };

    private static final Path FILE = Paths.get("timetable.txt");

    private final List<Booking> bookings = new ArrayList<>();

    public Booking get(String venue, int day, int slot) {
        for (Booking b : bookings) {
            if (b.getVenue().equals(venue) && b.getDay() == day && b.getSlot() == slot) {
                return b;
            }
        }
        return null;
    }

    public boolean isTaken(String venue, int day, int slot) {
        return get(venue, day, slot) != null;
    }

    public void add(Booking booking) {
        bookings.add(booking);
    }

    public void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Booking b : bookings) {
            lines.add(b.getLecturer() + "\t" + b.getCourse().getCode() + "\t" + b.getVenue()
                    + "\t" + b.getDay() + "\t" + b.getSlot());
        }
        Files.write(FILE, lines, StandardCharsets.UTF_8);
    }

    public void load() {
        if (!Files.exists(FILE)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] parts = line.split("\t");
                if (parts.length != 5) {
                    continue;
                }
                Course course = Course.find(parts[1]);
                String venue = parts[2];
                int day = Integer.parseInt(parts[3]);
                int slot = Integer.parseInt(parts[4]);
                boolean valid = course != null
                        && Arrays.asList(VENUES).contains(venue)
                        && day >= 0 && day < DAYS.length
                        && slot >= 0 && slot < SLOTS.length
                        && !isTaken(venue, day, slot);
                if (valid) {
                    bookings.add(new Booking(parts[0], course, venue, day, slot));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Could not read saved timetable: " + e.getMessage());
        }
    }
}
