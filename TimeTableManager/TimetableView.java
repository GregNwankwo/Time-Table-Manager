import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class TimetableView extends JFrame {

    private static final String ALL_WEEK = "All Week";
    private static final String ALL_VENUES = "All Venues";

    private final TimetableManager manager;
    private final JTable table = new JTable();
    private final JComboBox<String> dayBox;
    private final JComboBox<String> venueBox;

    public TimetableView(TimetableManager manager) {
        super(Main.TITLE);
        this.manager = manager;

        String[] dayOptions = new String[TimetableManager.DAYS.length + 1];
        dayOptions[0] = ALL_WEEK;
        System.arraycopy(TimetableManager.DAYS, 0, dayOptions, 1, TimetableManager.DAYS.length);
        dayBox = new JComboBox<>(dayOptions);

        String[] venueOptions = new String[TimetableManager.VENUES.length + 1];
        venueOptions[0] = ALL_VENUES;
        System.arraycopy(TimetableManager.VENUES, 0, venueOptions, 1, TimetableManager.VENUES.length);
        venueBox = new JComboBox<>(venueOptions);

        dayBox.addActionListener(e -> refresh());
        venueBox.addActionListener(e -> refresh());

        JButton printButton = new JButton("Export as PDF");
        printButton.addActionListener(e -> exportPdf());

        JButton excelButton = new JButton("Export to Excel");
        excelButton.addActionListener(e -> exportExcel());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Day:"));
        top.add(dayBox);
        top.add(new JLabel("Venue:"));
        top.add(venueBox);
        top.add(printButton);
        top.add(excelButton);

        // plain black and white look so the PDF has no color
        table.setRowHeight(28);
        table.setBackground(Color.WHITE);
        table.setForeground(Color.BLACK);
        table.setGridColor(Color.BLACK);
        table.setShowGrid(true);
        table.getTableHeader().setBackground(Color.WHITE);
        table.getTableHeader().setForeground(Color.BLACK);
        table.getTableHeader().setReorderingAllowed(false);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refresh();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 450);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void refresh() {
        String dayChoice = (String) dayBox.getSelectedItem();
        String venueChoice = (String) venueBox.getSelectedItem();
        boolean allWeek = ALL_WEEK.equals(dayChoice);
        boolean allVenues = ALL_VENUES.equals(venueChoice);

        // venues that are shown, and what the column headings are
        String[] venues = allVenues ? TimetableManager.VENUES : new String[] {venueChoice};
        String[] headings = allWeek ? TimetableManager.DAYS : venues;

        String[] columns = new String[headings.length + 1];
        columns[0] = "Time";
        System.arraycopy(headings, 0, columns, 1, headings.length);
        DefaultTableModel model = newModel(columns);

        int selectedDay = dayBox.getSelectedIndex() - 1; // -1 when All Week

        for (int slot = 0; slot < TimetableManager.SLOTS.length; slot++) {
            if (slot == TimetableManager.BREAK_BEFORE) {
                Object[] breakRow = new Object[columns.length];
                breakRow[0] = TimetableManager.BREAK_LABEL;
                for (int c = 1; c < columns.length; c++) {
                    breakRow[c] = "BREAK";
                }
                model.addRow(breakRow);
            }

            Object[] row = new Object[columns.length];
            row[0] = TimetableManager.SLOTS[slot];
            for (int col = 0; col < headings.length; col++) {
                if (allWeek) {
                    // column = a day, show every shown venue booked at that time
                    row[col + 1] = cellText(venues, allVenues, col, slot);
                } else {
                    // column = a venue, on the selected day
                    row[col + 1] = cellText(new String[] {venues[col]}, false, selectedDay, slot);
                }
            }
            model.addRow(row);
        }
        table.setModel(model);
    }

    private String cellText(String[] venues, boolean showVenue, int day, int slot) {
        StringBuilder text = new StringBuilder();
        for (String venue : venues) {
            Booking b = manager.get(venue, day, slot);
            if (b == null) {
                continue;
            }
            if (text.length() > 0) {
                text.append("; ");
            }
            if (showVenue) {
                text.append(venue).append(": ");
            }
            text.append(b.getCourse().getCode()).append(" (").append(b.getLecturer()).append(")");
        }
        return text.toString();
    }

    private DefaultTableModel newModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // Asks where to save, then writes an .xlsx file that opens in Excel.
    private void exportExcel() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("timetable.xlsx"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".xlsx")) {
            file = new File(file.getParentFile(), file.getName() + ".xlsx");
        }

        String title = "New Horizon Timetable - " + dayBox.getSelectedItem()
                + " - " + venueBox.getSelectedItem();
        try {
            ExcelExporter.export(table.getModel(), title, file);
            JOptionPane.showMessageDialog(this, "Saved to " + file.getAbsolutePath(),
                    Main.TITLE, JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not export: " + e.getMessage(),
                    Main.TITLE, JOptionPane.ERROR_MESSAGE);
        }
    }

    // Asks where to save, then writes the PDF directly (no printer needed).
    private void exportPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("timetable.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }

        String title = "New Horizon Timetable - " + dayBox.getSelectedItem()
                + " - " + venueBox.getSelectedItem();
        try {
            PdfExporter.export(table.getModel(), title, file);
            JOptionPane.showMessageDialog(this, "Saved to " + file.getAbsolutePath(),
                    Main.TITLE, JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not export: " + e.getMessage(),
                    Main.TITLE, JOptionPane.ERROR_MESSAGE);
        }
    }
}
