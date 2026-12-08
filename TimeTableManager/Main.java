import java.io.IOException;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.GridLayout;

public class Main {

    public static final String TITLE = "New Horizon Timetable";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::run);
    }

    private static void run() {
        TimetableManager manager = new TimetableManager();
        manager.load();

        boolean another;
        do {
            addEntry(manager);
            int choice = JOptionPane.showConfirmDialog(null,
                    "Do you want to select another period?",
                    TITLE, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            another = (choice == JOptionPane.YES_OPTION);
        } while (another);

        new TimetableView(manager);
    }

    private static void addEntry(TimetableManager manager) {
        // 1. Lecturer name
        String name = askName();
        if (name == null) {
            return;
        }

        // 2. Course
        Course course = (Course) JOptionPane.showInputDialog(null,
                "Select the course you are teaching:", TITLE,
                JOptionPane.QUESTION_MESSAGE, null, Course.ALL, Course.ALL[0]);
        if (course == null) {
            return;
        }

        // 3. Venue
        String venue = (String) JOptionPane.showInputDialog(null,
                "Select the venue:", TITLE,
                JOptionPane.QUESTION_MESSAGE, null,
                TimetableManager.VENUES, TimetableManager.VENUES[0]);
        if (venue == null) {
            return;
        }

        // 4. Day and time (repeat until a free slot is chosen or cancelled)
        JComboBox<String> dayBox = new JComboBox<>(TimetableManager.DAYS);
        JComboBox<String> slotBox = new JComboBox<>(TimetableManager.SLOTS);
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 6));
        panel.add(new JLabel("Choose the day you want to teach:"));
        panel.add(dayBox);
        panel.add(new JLabel("Choose the time:"));
        panel.add(slotBox);

        while (true) {
            int result = JOptionPane.showConfirmDialog(null, panel, TITLE,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            int day = dayBox.getSelectedIndex();
            int slot = slotBox.getSelectedIndex();

            Booking existing = manager.get(venue, day, slot);
            if (existing != null) {
                JOptionPane.showMessageDialog(null,
                        venue + " is already taken on " + TimetableManager.DAYS[day] + " "
                                + TimetableManager.SLOTS[slot] + " by " + existing.getLecturer()
                                + " (" + existing.getCourse().getCode() + ").\n"
                                + "Please select another day or time.",
                        TITLE, JOptionPane.ERROR_MESSAGE);
                continue;
            }

            manager.add(new Booking(name, course, venue, day, slot));
            try {
                manager.save();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "Your selection was added but could not be saved to file:\n" + e.getMessage(),
                        TITLE, JOptionPane.WARNING_MESSAGE);
            }
            JOptionPane.showMessageDialog(null,
                    course.getCode() + " booked in " + venue + " on "
                            + TimetableManager.DAYS[day] + ", " + TimetableManager.SLOTS[slot] + ".",
                    TITLE, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
    }

    private static String askName() {
        while (true) {
            String name = JOptionPane.showInputDialog(null,
                    "Enter your name:", TITLE, JOptionPane.QUESTION_MESSAGE);
            if (name == null) {
                return null;
            }
            name = name.replace("\t", " ").trim();
            if (!name.isEmpty()) {
                return name;
            }
            JOptionPane.showMessageDialog(null, "Name cannot be empty.",
                    TITLE, JOptionPane.ERROR_MESSAGE);
        }
    }
}
