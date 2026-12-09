# New Horizon Timetable

A Java Swing timetable management system. Lecturers book teaching slots through pop-up dialogs, and the finished timetable can be viewed by day or venue and exported to PDF or Excel.

## Features
- Lecturer enters their name, picks a course (31 courses), a venue (RM1-3, Studio1-3), then a day and time.
- Hourly slots from 7 AM to 1 PM and 2 PM to 6 PM. 1-2 PM is the break and cannot be booked.
- A venue already taken at that day and time shows an error and asks again.
- Needs a double period? Book the same course again for the next hour.
- After each booking the program asks whether to continue. When the lecturer is done, the timetable window opens.
- View by day (All Week, Monday-Friday) and by venue (All Venues or one room).
- Bookings are saved to `timetable.txt` and reloaded on startup.
- Export the current view to PDF or Excel (black and white).

## Files
| File | Purpose |
|---|---|
| `Main.java` | Entry point and the pop-up dialog loop |
| `Course.java` | The course list and lookup by code |
| `Booking.java` | One booking: lecturer, course, venue, day, slot |
| `TimetableManager.java` | Stores bookings, clash check, save and load |
| `TimetableView.java` | Timetable window with filters and export buttons |
| `PdfExporter.java` | Writes the PDF (uses Apache PDFBox) |
| `ExcelExporter.java` | Writes the `.xlsx` file (built-in Java only) |

## Setup and Run
1. Requires a recent JDK (Java 17 or newer is recommended).
2. For PDF export, add `pdfbox-app-3.0.3.jar` to the project (IntelliJ: File > Project Structure > Modules > Dependencies > + > JARs or Directories).
3. Run `Main`.

Delete `timetable.txt` if you change the saved data format.
