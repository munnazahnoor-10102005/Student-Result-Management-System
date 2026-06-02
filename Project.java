import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

// Interface for result calculations
interface ResultCalculator {
    double passMarks = 50;
    double calculateTotal();
    double calculatePercentage();
    String calculateGrade();
}

// Course Instructor
class CourseInstructor implements Serializable {
    protected String name, qualification;
    public CourseInstructor(String name, String qualification) { this.name = name; this.qualification = qualification; }
    public String getName() { return name; }
    public String getQualification() { return qualification; }
    public void setName(String name) { this.name = name; }
    public void setQualification(String qualification) { this.qualification = qualification; }
}

// Course
class Course implements Serializable {
    private String code, title;
    private int creditHours;
    private CourseInstructor instructor;
    public static int totalCourses = 0;

    public Course(String code, String title, int creditHours, CourseInstructor instructor) {
        this.code = code; this.title = title; this.creditHours = creditHours; this.instructor = instructor;
        totalCourses++;
    }

    public String getCode() { return code; }
    public String getTitle() { return title; }
    public int getCreditHours() { return creditHours; }
    public CourseInstructor getInstructor() { return instructor; }


public void setInstructor(CourseInstructor instructor) {
    this.instructor = instructor;
}


    public void setTitle(String title) { this.title = title; }
}

// Result Entry
class ResultEntry implements Serializable {
    private Course course;
    private double marksObtained;
    public ResultEntry(Course course, double marksObtained) { this.course = course; this.marksObtained = marksObtained; }
    public Course getCourse() { return course; }
    public double getMarksObtained() { return marksObtained; }
    public void setMarksObtained(double marksObtained) { this.marksObtained = marksObtained; }
    @Override
    public String toString() { return course.getTitle() + ": " + marksObtained; }
}

// Transcript
class Transcript implements Serializable {
    private ArrayList<ResultEntry> results = new ArrayList<>();
    public void addResult(ResultEntry r) { results.add(r); }
    public void removeResult(int index) { results.remove(index); }
    public ArrayList<ResultEntry> getResults() { return results; }
    public double getTotalMarks() { double total = 0; for (ResultEntry r: results) total += r.getMarksObtained(); return total; }
    public int getResultCount() { return results.size(); }
}

// Abstract Student
abstract class Student implements ResultCalculator, Serializable {
    protected String id, name, program;
    protected Transcript transcript;
    public static int totalStudents = 0;

    public Student(String id, String name, String program) {
        this.id = id; this.name = name; this.program = program;
        transcript = new Transcript(); totalStudents++;
    }

    public void addCourse(ResultEntry r) { transcript.addResult(r); }
    public void removeCourse(int index) { transcript.removeResult(index); }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getProgram() { return program; }
    public void setName(String name) { this.name = name; }
    public Transcript getTranscript() { return transcript; }

    public abstract double calculateGPA();
}



// Science Student
class ScienceStudent extends Student {
    public ScienceStudent(String id, String name) { super(id, name, "Science"); }
    @Override public double calculateTotal() { return transcript.getTotalMarks(); }
    @Override public double calculatePercentage() { return calculateTotal()/transcript.getResultCount(); }
    @Override public String calculateGrade() {
        double p = calculatePercentage();
        if(p >= 85) return "A";
        else if(p >= 70) return "B";
        else if(p >= passMarks) return "C";
        else return "F";
    }
    @Override public double calculateGPA() { return calculatePercentage()/25; }
}

// Arts Student
class ArtsStudent extends Student {
    public ArtsStudent(String id, String name) { super(id, name, "Arts"); }
    @Override public double calculateTotal() { return transcript.getTotalMarks(); }
    @Override public double calculatePercentage() { return calculateTotal()/transcript.getResultCount(); }
    @Override public String calculateGrade() {
        double p = calculatePercentage();
        if(p >= 80) return "A";
        else if(p >= 65) return "B";
        else if(p >= passMarks) return "C";
        else return "F";
    }
    @Override public double calculateGPA() { return calculatePercentage()/25; }
}

// Engineering Student
class EngineeringStudent extends Student {
    public EngineeringStudent(String id, String name) { super(id, name, "Engineering"); }
    @Override public double calculateTotal() { return transcript.getTotalMarks(); }
    @Override public double calculatePercentage() { return calculateTotal()/transcript.getResultCount(); }
    @Override public String calculateGrade() {
        double p = calculatePercentage();
        if(p >= 90) return "A";
        else if(p >= 75) return "B";
        else if(p >= passMarks) return "C";
        else return "F";
    }
    @Override public double calculateGPA() { return calculatePercentage()/25; }
}

// Record List
class RecordList<T> implements Serializable {
    private ArrayList<T> items = new ArrayList<>();
    

    public void add(T item) { items.add(item); }
    public void remove(T item) { items.remove(item); }
    public ArrayList<T> getAll() { return items; }
}

// Data Store
class DataStore<T> {
    public void saveToFile(String file, ArrayList<T> items) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) { out.writeObject(items); }
        catch(Exception e) { e.printStackTrace(); }
    }
    public ArrayList<T> loadFromFile(String file) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) { return (ArrayList<T>) in.readObject(); }
        catch(Exception e) { return new ArrayList<>(); }
    }
}

// GUI Main Class

public class Project extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private RecordList<Student> studentList = new RecordList<>();
    


    private DataStore<Student> store = new DataStore<>();
    private CardLayout cardLayout;
private JPanel mainPanel;


    public Project() {
        setTitle("Student Result Management System");
        setSize(1000, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Student Result Management System", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setOpaque(true);
        title.setBackground(new Color(9,132,227));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);


        model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("Program");
        model.addColumn("Total");
        model.addColumn("Percentage");
        model.addColumn("Grade");
        model.addColumn("GPA");

        table = new JTable(model);
       // JScrollPane scroll = new JScrollPane(table);
    

        // Grade column renderer (only letters colored)
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public void setValue(Object value) {
                if (value != null) {
                    String grade = value.toString();
                    setText(grade);
                    switch (grade) {
                        case "A" -> setForeground(Color.GREEN);
                        case "B" -> setForeground(Color.YELLOW.darker());
                        case "C" -> setForeground(Color.ORANGE);
                        case "F" -> setForeground(Color.RED);
                        default -> setForeground(Color.BLACK);
                    }
                } else {
                    setText("");
                    setForeground(Color.BLACK);
                }
            }
        });


        cardLayout = new CardLayout();
mainPanel = new JPanel(cardLayout);

mainPanel.add(createMenuPanel(), "MENU");
mainPanel.add(createTablePanel(), "TABLE");

add(mainPanel);
cardLayout.show(mainPanel, "MENU"); // FIRST SCREEN


        // Preload 3 sample students
        preloadSampleData();
    }
    private JPanel createMenuPanel() {

    JPanel panel = new JPanel(new GridLayout(4,2,15,15));
    panel.setBorder(BorderFactory.createEmptyBorder(50,50,50,50));

    JButton addStudent = new JButton("Add Student");
    JButton addCourse = new JButton("Add Course");
    JButton addInstructor = new JButton("Add Instructor");

JButton assignCourseBtn = new JButton("Assign Course");

    JButton search = new JButton("Search Student");

    JButton save = new JButton("Save");
    JButton load = new JButton("Load");
    JButton globalMetrics = new JButton("Display Global Metrics");

    JButton exit = new JButton("Exit");

    panel.add(addStudent);
  panel.add(assignCourseBtn);
    panel.add(addCourse);
    panel.add(search);
    panel.add(save);
    panel.add(addInstructor);

    panel.add(load);
    panel.add(exit);

    // BUTTON ACTIONS
    addStudent.addActionListener(e -> addStudentDialog());
    assignCourseBtn.addActionListener(e -> assignCourseDialog());
    addCourse.addActionListener(e -> addCourseDialog());
    

    search.addActionListener(e -> searchStudent());
    save.addActionListener(e -> saveData());
    load.addActionListener(e -> loadData());
    addInstructor.addActionListener(e -> addInstructorDialog());

  
    globalMetrics.addActionListener(e -> displayGlobalMetrics());


    exit.addActionListener(e -> System.exit(0));

    return panel;
}
private JPanel createTablePanel() {
JPanel panel = new JPanel(new BorderLayout());
panel.add(new JScrollPane(table), BorderLayout.CENTER);


    JButton back = new JButton("Back to Menu");
    back.addActionListener(e -> cardLayout.show(mainPanel, "MENU"));

    panel.add(back, BorderLayout.SOUTH);

    return panel;
}


    private void preloadSampleData() {
        CourseInstructor inst = new CourseInstructor("Dr. Ahmed", "PhD");
        Course phy = new Course("PHY101", "Physics", 3, inst);
        Course math = new Course("MTH101", "Math", 3, inst);

        Student s1 = new ScienceStudent("S001", "Ali");
       // s1.addCourse(new ResultEntry(phy, 85));
        //s1.addCourse(new ResultEntry(math, 90));

        Student s2 = new ArtsStudent("A001", "Ayesha");
        //s2.addCourse(new ResultEntry(phy, 72));
        //s2.addCourse(new ResultEntry(math, 76));

        Student s3 = new EngineeringStudent("E001", "Hamza");
        //s3.addCourse(new ResultEntry(phy, 88));
        //s3.addCourse(new ResultEntry(math, 94));
        s1.addCourse(new ResultEntry(phy, 85));
        s2.addCourse(new ResultEntry(phy, 75));
        s3.addCourse(new ResultEntry(math, 92));

        studentList.add(s1);
        studentList.add(s2);
        studentList.add(s3);

        loadTable();
    }

    private void loadTable() {
        model.setRowCount(0);
        for (Student s : studentList.getAll()) {
            model.addRow(new Object[]{
                    s.getId(),
                    s.getName(),
                    s.getProgram(),
                    /*s.calculateTotal(),
                    s.calculatePercentage(),
                    s.calculateGrade(),
                    s.calculateGPA()*/
                    String.format("%.2f", s.calculateTotal()),
                    String.format("%.2f %%", s.calculatePercentage()),
                    s.calculateGrade(),
                    String.format("%.2f", s.calculateGPA())
            });
        }
    }
   

private void assignCourseDialog() {
    // 1️⃣ Student ID mangna
    String sid = JOptionPane.showInputDialog(this, "Enter Student ID:");
    if (sid == null || sid.trim().isEmpty()) return;

    Student selectedStudent = null;
    for (Student s : studentList.getAll()) {
        if (s.getId().equalsIgnoreCase(sid)) {
            selectedStudent = s;
            break;
        }
    }

    if (selectedStudent == null) {
        JOptionPane.showMessageDialog(this, "Student not found!");
        return;
    }

    // 2️⃣ Kitny courses assign karne hain
    int totalCoursesToAssign;
    while (true) {
        String input = JOptionPane.showInputDialog(this, "How many courses do you want to assign?");
        if (input == null) return;
        try {
            totalCoursesToAssign = Integer.parseInt(input);
            if (totalCoursesToAssign <= 0) throw new NumberFormatException();
            break;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid positive number");
        }
    }

    // 3️⃣ Show all courses student can choose from
    ArrayList<ResultEntry> existingResults = selectedStudent.getTranscript().getResults();
    if (existingResults.isEmpty()) {
        JOptionPane.showMessageDialog(this, "No courses available. Add courses first!");
        return;
    }

    StringBuilder coursesList = new StringBuilder("Available Courses:\n");
    for (ResultEntry r : existingResults) {
        coursesList.append(r.getCourse().getCode()).append(" - ").append(r.getCourse().getTitle()).append("\n");
    }

    JOptionPane.showMessageDialog(this, coursesList.toString());

    // 4️⃣ Select courses by entering course codes (repeat for totalCoursesToAssign)
    ArrayList<ResultEntry> assignedCourses = new ArrayList<>();
    for (int i = 0; i < totalCoursesToAssign; i++) {
        String code = JOptionPane.showInputDialog(this, "Enter course code to assign (" + (i + 1) + "/" + totalCoursesToAssign + "):");
        if (code == null || code.trim().isEmpty()) {
            i--; // repeat
            continue;
        }

        ResultEntry selectedCourse = null;
        for (ResultEntry r : existingResults) {
            if (r.getCourse().getCode().equalsIgnoreCase(code)) {
                selectedCourse = r;
                break;
            }
        }

        if (selectedCourse == null) {
            JOptionPane.showMessageDialog(this, "Invalid course code! Try again.");
            i--; // repeat
        } else {
            assignedCourses.add(selectedCourse);
        }
    }

    // 5️⃣ Save assigned courses somewhere (for simplicity, already in transcript)
    // No need to add again because student already has the course in transcript
    JOptionPane.showMessageDialog(this, "Courses assigned successfully to " + selectedStudent.getName());

    // 6️⃣ Optional: reload table to show changes
    loadTable();
}



    private void addInstructorDialog() {

    int row = table.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Please select a student from table first.");
        return;
    }

    Student student = studentList.getAll().get(row);

    if (student.getTranscript().getResults().isEmpty()) {
        JOptionPane.showMessageDialog(this, "This student has no courses.");
        return;
    }

    // Instructor name
    String name = JOptionPane.showInputDialog(this, "Enter Instructor Name:");
    if (name == null || name.trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Invalid instructor name.");
        return;
    }

    // Instructor qualification
    String qualification = JOptionPane.showInputDialog(this, "Enter Instructor Qualification:");
    if (qualification == null || qualification.trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Invalid qualification.");
        return;
    }

    CourseInstructor instructor = new CourseInstructor(name, qualification);

    // Select course
    ArrayList<ResultEntry> results = student.getTranscript().getResults();
    String[] courseTitles = new String[results.size()];

    for (int i = 0; i < results.size(); i++) {
        courseTitles[i] = results.get(i).getCourse().getTitle();
    }

    String selectedCourse = (String) JOptionPane.showInputDialog(
            this,
            "Select Course:",
            "Assign Instructor",
            JOptionPane.QUESTION_MESSAGE,
            null,
            courseTitles,
            courseTitles[0]
    );

    if (selectedCourse == null) return;

    // Assign instructor to selected course
    for (ResultEntry r : results) {
        if (r.getCourse().getTitle().equals(selectedCourse)) {
            r.getCourse().getInstructor().setName(instructor.getName());
            r.getCourse().getInstructor().setQualification(instructor.getQualification());
            break;
        }
    }

    JOptionPane.showMessageDialog(this,
            "Instructor assigned successfully!\n\n" +
            "Name: " + name +
            "\nQualification: " + qualification +
            "\nCourse: " + selectedCourse);
}

private void displayGlobalMetrics() {

    int totalStudents = Student.totalStudents;
    int totalCourses = Course.totalCourses;
    double passingMarks = ResultCalculator.passMarks;

    JOptionPane.showMessageDialog(this,
            "📊 Global Metrics\n\n" +
            "Total Students: " + totalStudents +
            "\nTotal Courses: " + totalCourses +
            "\nPassing Marks: " + passingMarks,
            "Global Metrics",
            JOptionPane.INFORMATION_MESSAGE
    );
}
private void addStudentDialog() {
    // Student Type
    String[] types = {"Science", "Arts", "Engineering"};
    String type = (String) JOptionPane.showInputDialog(
            this,
            "Select Student Type:",
            "Add Student",
            JOptionPane.QUESTION_MESSAGE,
            null,
            types,
            types[0]
    );
    if (type == null) return;

    // Student ID
    String id;
    while (true) {
        id = JOptionPane.showInputDialog(this, "Enter Student ID:");
        if (id == null) return;
        if (id.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Invalid ID!");
        } else break;
    }

    // Student Name
    String name;
    while (true) {
        name = JOptionPane.showInputDialog(this, "Enter Student Name:");
        if (name == null) return;
        if (name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Invalid Name!");
        } else break;
    }

    // Create Student
    Student s;
    switch (type) {
        case "Science" -> s = new ScienceStudent(id, name);
        case "Arts" -> s = new ArtsStudent(id, name);
        default -> s = new EngineeringStudent(id, name);
    }

    studentList.add(s);
    loadTable();
    JOptionPane.showMessageDialog(this, "Student added: " + name);
}

    private void addCourseDialog() {
    // 1️⃣ Course Code
    String code;
    while (true) {
        code = JOptionPane.showInputDialog(this, "Enter Course Code:");
        if (code == null) return;
        if (code.trim().isEmpty() || !code.matches("[A-Za-z0-9]+")) {
            JOptionPane.showMessageDialog(this, "Invalid Course Code. Use letters/numbers only.");
        } else break;
    }

    // 2️⃣ Course Title
    String title;
    while (true) {
        title = JOptionPane.showInputDialog(this, "Enter Course Title:");
        if (title == null) return;
        if (title.trim().isEmpty() || !title.matches("[A-Za-z ]+")) {
            JOptionPane.showMessageDialog(this, "Invalid Course Title.");
        } else break;
    }

    // 3️⃣ Credit Hours
    int credits;
    while (true) {
        String creditStr = JOptionPane.showInputDialog(this, "Enter Credit Hours:");
        if (creditStr == null) return;
        try {
            credits = Integer.parseInt(creditStr);
            if (credits <= 0) throw new NumberFormatException();
            break;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid credit hours. Enter a positive number.");
        }
    }

    // 4️⃣ Select Student
    ArrayList<Student> allStudents = studentList.getAll();
    if (allStudents.isEmpty()) {
        JOptionPane.showMessageDialog(this, "No students available. Add a student first!");
        return;
    }

    String[] studentNames = new String[allStudents.size()];
    for (int i = 0; i < allStudents.size(); i++) {
        studentNames[i] = allStudents.get(i).getId() + " - " + allStudents.get(i).getName();
    }

    String selectedStudentStr = (String) JOptionPane.showInputDialog(
            this,
            "Select Student:",
            "Choose Student",
            JOptionPane.QUESTION_MESSAGE,
            null,
            studentNames,
            studentNames[0]
    );

    if (selectedStudentStr == null) return;

    // Parse selected student
    String selectedId = selectedStudentStr.split(" - ")[0];
    Student s = null;
    for (Student stu : allStudents) {
        if (stu.getId().equals(selectedId)) {
            s = stu;
            break;
        }
    }

    if (s == null) return;

    // 5️⃣ Default Instructor
    CourseInstructor defaultInstructor = new CourseInstructor("TBD", "TBD");

    // 6️⃣ Create Course & ResultEntry (marks can be 0 initially)
    Course course = new Course(code, title, credits, defaultInstructor);
    ResultEntry entry = new ResultEntry(course, 0); // initial marks = 0

    s.addCourse(entry); // Add course to student's transcript
    JOptionPane.showMessageDialog(this, "Course added successfully to " + s.getName() + "!");

    loadTable(); // Refresh table
}


   


    private void searchStudent() {
        String id = JOptionPane.showInputDialog(this, "Enter Student ID:");
        if (id == null || id.trim().isEmpty()) return;
        for (Student s : studentList.getAll()) {
            if (s.getId().equalsIgnoreCase(id)) {
                JOptionPane.showMessageDialog(this,
                        "ID: " + s.getId() +
                                "\nName: " + s.getName() +
                                "\nProgram: " + s.getProgram() +
                                "\nTotal: " + s.calculateTotal() +
                                "\nPercentage: " + s.calculatePercentage() +
                                "\nGrade: " + s.calculateGrade() +
                                "\nGPA: " + s.calculateGPA());
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Id not valid. Please enter correct id.");
    }

    private void saveData() {
    try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("students.dat"))) {
        out.writeObject(studentList.getAll()); // ✅ save actual ArrayList<Student>
        JOptionPane.showMessageDialog(this,"Data saved successfully");
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this,"Error saving data");
    }
}

    private void loadData() {
    try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("students.dat"))) {
        ArrayList<Student> loadedStudents = (ArrayList<Student>) in.readObject();
        studentList = new RecordList<>(); // reset
        for (Student s : loadedStudents) {
            studentList.add(s);
        }
        loadTable();
        JOptionPane.showMessageDialog(this,"Data loaded successfully");
    } catch (Exception e) {
        // Agar file exist na kare ya kuch error ho
        JOptionPane.showMessageDialog(this,"No saved data found");
    }
}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Project().setVisible(true));
    }
}