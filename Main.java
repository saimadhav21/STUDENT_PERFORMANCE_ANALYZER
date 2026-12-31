import java.io.IOException;
import java.util.*;

public class Main {
    private Scanner scanner;
    private FileManager fileManager;
    private StudentManager studentManager;
    private MarksManager marksManager;
    private AnalysisManager analysisManager;
    private ReportManager reportManager;

    public Main() throws IOException {
        scanner = new Scanner(System.in);
        fileManager = new FileManager();
        fileManager.createFiles();

        studentManager = new StudentManager(fileManager);
        marksManager = new MarksManager(fileManager);

        ArrayList<String> gradeNames = new ArrayList<String>();
        ArrayList<Double> gradeMins = new ArrayList<Double>();
        double passMark = fileManager.loadGradeRules(gradeNames, gradeMins);

        analysisManager = new AnalysisManager(studentManager, marksManager, passMark, gradeNames, gradeMins);
        reportManager = new ReportManager(studentManager, marksManager, analysisManager);
    }

    public static void main(String[] args) throws IOException {
        Main app = new Main();
        app.start();
    }

    private void start() throws IOException {
        System.out.println("=== Student Performance Analyzer ===");
        System.out.println("Date & Time: " + FileManager.getCurrentDateTime());
        System.out.println("Loaded " + studentManager.getAll().size() + " student(s), "
                + marksManager.getAll().size() + " result(s).");

        while (true) {
            printMenu();
            int choice = readInt("Choice: ", 0, 14);
            if (choice == 0) {
                System.out.println("Goodbye!");
                break;
            }
            handleChoice(choice);
        }
        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n1. Add Student       2. Enter/Update Marks   3. Update Student   4. Delete Student");
        System.out.println("5. All Students      6. Top 5                7. Below Average    8. High/Low Subjects");
        System.out.println("9. Branch Rankings  10. Search              11. Subject Toppers 12. Class Stats");
        System.out.println("13. Compare Exams   14. Student Report       0. Exit");
    }

    private void handleChoice(int choice) throws IOException {
        switch (choice) {
            case 1:
                addStudent();
                break;
            case 2:
                enterMarks();
                break;
            case 3:
                updateStudent();
                break;
            case 4:
                deleteStudent();
                break;
            case 5:
                reportManager.showAll(askExam());
                break;
            case 6:
                reportManager.showTop5(askExam());
                break;
            case 7:
                reportManager.showBelowAvg(askExam());
                break;
            case 8:
                reportManager.showHighLowSubjects(askExam());
                break;
            case 9:
                reportManager.showBranchRanks(askExam());
                break;
            case 10:
                String query = readText("ID or Name: ");
                reportManager.showSearch(studentManager.search(query), askExam());
                break;
            case 11:
                reportManager.showToppers(askExam());
                break;
            case 12:
                reportManager.showStats(askExam());
                break;
            case 13:
                compareExams();
                break;
            case 14:
                showReport();
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private void addStudent() throws IOException {
        String id = readText("Student ID: ");
        if (studentManager.find(id) != null) {
            System.out.println("ID already exists.");
            return;
        }
        String name = readText("Name: ");
        String branch = readText("Branch: ");
        int year = readInt("Year (1-4): ", 1, 4);
        String section = readText("Section: ");
        String contact = readContact();

        Student student = new Student(id, name, branch, year, section, contact);
        studentManager.add(student);
        fileManager.logActivity("ADD_STUDENT", student.getStudentId() + " - " + student.getName());
        System.out.println("Student saved. Created On: " + student.getCreatedAt());
    }

    private void enterMarks() throws IOException {
        Student student = studentManager.find(readText("Student ID: "));
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        int examNo = askExam();
        ExamResult existing = marksManager.find(student.getStudentId(), examNo);
        String[] subjects = marksManager.getSubjects();

        if (existing != null) {
            int mode = readInt("1. All 5 marks  2. One subject: ", 1, 2);
            if (mode == 2) {
                for (int i = 0; i < 5; i++) {
                    System.out.println((i + 1) + ". " + subjects[i] + " (" + existing.getMark(i) + ")");
                }
                int subjectIndex = readInt("Subject (1-5): ", 1, 5) - 1;
                double newMark = readDouble("New mark (0-100): ", 0, 100);
                marksManager.updateOne(existing, subjectIndex, newMark);
                fileManager.logActivity("UPDATE_MARK", student.getStudentId() + " - Exam " + examNo
                        + ", " + subjects[subjectIndex] + " = " + newMark);
                System.out.println("Mark updated.");
                return;
            }
        }

        double[] marks = new double[5];
        for (int i = 0; i < 5; i++) {
            marks[i] = readDouble(subjects[i] + " (0-100): ", 0, 100);
        }
        marksManager.saveMarks(student.getStudentId(), examNo, marks);
        String action = (existing == null) ? "ADD_MARKS" : "UPDATE_MARKS";
        fileManager.logActivity(action, student.getStudentId() + " - Exam " + examNo);
        System.out.println("Marks saved.");
    }

    private void updateStudent() throws IOException {
        Student student = studentManager.find(readText("Student ID: "));
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        int field = readInt("1. Name  2. Branch  3. Year  4. Section  5. Contact: ", 1, 5);
        String fieldName;
        if (field == 1) {
            student.setName(readText("New Name: "));
            fieldName = "Name";
        } else if (field == 2) {
            student.setBranch(readText("New Branch: "));
            fieldName = "Branch";
        } else if (field == 3) {
            student.setYear(readInt("New Year (1-4): ", 1, 4));
            fieldName = "Year";
        } else if (field == 4) {
            student.setSection(readText("New Section: "));
            fieldName = "Section";
        } else {
            student.setContact(readContact());
            fieldName = "Contact";
        }
        studentManager.save();
        fileManager.logActivity("UPDATE_STUDENT", student.getStudentId() + " - Updated " + fieldName);
        System.out.println("Student updated.");
    }

    private void deleteStudent() throws IOException {
        Student student = studentManager.find(readText("Student ID: "));
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        String answer = readText("Delete " + student.getName() + "? (yes/no): ");
        if (answer.equalsIgnoreCase("yes")) {
            studentManager.delete(student, marksManager);
            fileManager.logActivity("DELETE_STUDENT", student.getStudentId() + " - " + student.getName());
            System.out.println("Student deleted.");
        }
    }

    private void compareExams() {
        int mode = readInt("1. One student  2. All students: ", 1, 2);
        if (mode == 1) {
            Student student = studentManager.find(readText("Student ID: "));
            if (student == null) {
                System.out.println("Student not found.");
            } else {
                reportManager.showCompareOne(student);
            }
        } else {
            reportManager.showCompareAll();
        }
    }

    private void showReport() {
        Student student = studentManager.find(readText("Student ID: "));
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        reportManager.showReport(student, askExam());
    }

    private int askExam() {
        return readInt("Exam (1/2): ", 1, 2);
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return min;
            }
            String input = scanner.nextLine().trim();
            if (FileManager.isInt(input) && input.length() <= 9) {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
            }
            System.out.println("Enter a whole number (" + min + "-" + max + ").");
        }
    }

    private double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return min;
            }
            String input = scanner.nextLine().trim();
            if (FileManager.isDouble(input)) {
                double value = Double.parseDouble(input);
                if (value >= min && value <= max) {
                    return value;
                }
            }
            System.out.println("Enter a number (" + min + "-" + max + ").");
        }
    }

    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return "";
            }
            String input = scanner.nextLine().trim();
            if (!input.isEmpty() && !input.contains("|")) {
                return input;
            }
            System.out.println("Required, and cannot contain '|'.");
        }
    }

    private String readContact() {
        while (true) {
            String input = readText("Contact (10 digits): ");
            if (input.length() == 10 && FileManager.isInt(input) && input.charAt(0) != '-') {
                return input;
            }
            System.out.println("Enter exactly 10 digits.");
        }
    }
}
