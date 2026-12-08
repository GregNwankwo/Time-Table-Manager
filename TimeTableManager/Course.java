public class Course {

    private final String code;
    private final String title;

    public Course(String code, String title) {
        this.code = code;
        this.title = title;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public String toString() {
        return code + " - " + title;
    }

    public static final Course[] ALL = {
            new Course("BU-GST 317", "Fundamentals of Christian Faith"),
            new Course("CSC 301", "Data Structures"),
            new Course("CSC 309", "Artificial Intelligence"),
            new Course("ICT 305", "Data Communication System Network"),
            new Course("BU-GST 031", "Citizenship Orientation"),
            new Course("BU-CSC 307", "Linux System Administration"),
            new Course("BU-CSC 313", "Object Oriented Programming Techniques and Applications"),
            new Course("BU-CSC 333", "Database System Design, Implementation and Management"),
            new Course("BU-COS 325", "Introduction to Machine Learning"),
            new Course("COS 201", "Computer Programming 1"),
            new Course("COS 102", "Problem Solving"),
            new Course("INS 204", "System Analysis and Design"),
            new Course("IFT 212", "Computer Architecture and Organization"),
            new Course("BU-GST 200", "Communication in French"),
            new Course("GST 212", "Philosophy Logic and Human Existence"),
            new Course("MTH 202", "Elementary Differential Equations"),
            new Course("BU-GST 220", "Origins and Science"),
            new Course("BU-CSC 214", "Operations Research"),
            new Course("BU-SEN 212", "Internet Technology Web Application Development"),
            new Course("CYB 206", "Intro to Cybersecurity and Strategy"),
            new Course("BU-GST 022", "Citizenship Orientation"),
            new Course("MTH 201", "Mathematical Methods 1"),
            new Course("IFT 211", "Digital Logic Design"),
            new Course("BU-GST 021", "Citizenship Orientation"),
            new Course("BU-GST 215", "Adventist Heritage"),
            new Course("COS 101", "Introduction to Computer Science"),
            new Course("BU-COS 209", "Innovation in Web Design and Development"),
            new Course("ENT 211", "Entrepreneurship and Innovation"),
            new Course("CSC 203", "Discrete Structures"),
            new Course("BU-GST 221", "Introduction to Agriculture"),
            new Course("SEN 201", "Introduction to Software Engineering")
    };

    public static Course find(String code) {
        for (Course c : ALL) {
            if (c.code.equals(code)) {
                return c;
            }
        }
        return null;
    }
}
