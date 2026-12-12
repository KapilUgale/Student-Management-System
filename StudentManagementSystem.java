import java.io.*;
import java.util.*;

/**
 * Console-based Student Management System.
 * Stores records in students.csv in the current directory.
 */
public class StudentManagementSystem {
    private static final String FILE_NAME = "students.csv";
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final Map<Integer, Student> students = new LinkedHashMap<>();

    static class Student {
        int id;
        String name;
        String course;
        double marks;

        Student(int id, String name, String course, double marks) {
            this.id = id;
            this.name = name;
            this.course = course;
            this.marks = marks;
        }

        String toCsv() {
            return id + "," + name.replace(",", " ") + "," +
                   course.replace(",", " ") + "," + marks;
        }

        public String toString() {
            return String.format("ID: %d | Name: %s | Course: %s | Marks: %.2f",
                                 id, name, course, marks);
        }
    }

    public static void main(String[] args) {
        loadStudents();
        while (true) {
            System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
            System.out.println("1. Add student");
            System.out.println("2. View all students");
            System.out.println("3. Search student by ID");
            System.out.println("4. Update student");
            System.out.println("5. Delete student");
            System.out.println("6. Exit");
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1: addStudent(); break;
                case 2: viewStudents(); break;
                case 3: searchStudent(); break;
                case 4: updateStudent(); break;
                case 5: deleteStudent(); break;
                case 6:
                    saveStudents();
                    System.out.println("Records saved. Goodbye!");
                    return;
                default: System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void addStudent() {
        int id = readInt("Student ID: ");
        if (students.containsKey(id)) {
            System.out.println("That ID already exists.");
            return;
        }
        String name = readText("Student name: ");
        String course = readText("Course: ");
        double marks = readDouble("Marks (0-100): ");
        if (marks < 0 || marks > 100) {
            System.out.println("Marks must be between 0 and 100.");
            return;
        }
        students.put(id, new Student(id, name, course, marks));
        saveStudents();
        System.out.println("Student added successfully.");
    }

    private static void viewStudents() {
        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }
        students.values().forEach(System.out::println);
    }

    private static void searchStudent() {
        int id = readInt("Enter student ID: ");
        Student student = students.get(id);
        System.out.println(student == null ? "Student not found." : student);
    }

    private static void updateStudent() {
        int id = readInt("Enter student ID to update: ");
        Student student = students.get(id);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        student.name = readText("New name: ");
        student.course = readText("New course: ");
        double marks = readDouble("New marks (0-100): ");
        if (marks < 0 || marks > 100) {
            System.out.println("Invalid marks. Update cancelled.");
            return;
        }
        student.marks = marks;
        saveStudents();
        System.out.println("Student updated successfully.");
    }

    private static void deleteStudent() {
        int id = readInt("Enter student ID to delete: ");
        if (students.remove(id) == null) {
            System.out.println("Student not found.");
        } else {
            saveStudents();
            System.out.println("Student deleted successfully.");
        }
    }

    private static void loadStudents() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length == 4) {
                    try {
                        Student s = new Student(Integer.parseInt(p[0]), p[1], p[2],
                                                Double.parseDouble(p[3]));
                        students.put(s.id, s);
                    } catch (NumberFormatException ignored) {
                        System.out.println("Skipping invalid record: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load records: " + e.getMessage());
        }
    }

    private static void saveStudents() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Student student : students.values()) writer.println(student.toCsv());
        } catch (IOException e) {
            System.out.println("Could not save records: " + e.getMessage());
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(SCANNER.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Enter a valid whole number."); }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Double.parseDouble(SCANNER.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Enter a valid number."); }
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }
}
