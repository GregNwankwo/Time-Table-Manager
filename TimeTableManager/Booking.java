public class Booking {

    private final String lecturer;
    private final Course course;
    private final String venue;
    private final int day;   // index into TimetableManager.DAYS
    private final int slot;  // index into TimetableManager.SLOTS

    public Booking(String lecturer, Course course, String venue, int day, int slot) {
        this.lecturer = lecturer;
        this.course = course;
        this.venue = venue;
        this.day = day;
        this.slot = slot;
    }

    public String getLecturer() {
        return lecturer;
    }

    public Course getCourse() {
        return course;
    }

    public String getVenue() {
        return venue;
    }

    public int getDay() {
        return day;
    }

    public int getSlot() {
        return slot;
    }
}
