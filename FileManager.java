import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class FileManager {
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String legacyStudentHeader = "studentId|name|branch|year|section|contact";
    private String studentHeader = "studentId|name|branch|year|section|contact|createdAt";
    private String resultHeader = "studentId|examNo|m0|m1|m2|m3|m4";
    private String activityLogHeader = "timestamp|action|details";

    private File studentsFile;
    private File resultsFile;
    private File subjectsFile;
    private File gradeRulesFile;
    private File activityLogFile;

    public FileManager() {
        String folder = "data";
        studentsFile = new File(folder, "students.txt");
        resultsFile = new File(folder, "results.txt");
        subjectsFile = new File(folder, "subjects.txt");
        gradeRulesFile = new File(folder, "grade_rules.txt");
        activityLogFile = new File(folder, "activity_log.txt");
    }

    // Current date and time using the Java Date and Time API (java.time)
    public static String getCurrentDateTime() {
        return LocalDateTime.now().format(DATE_TIME_FORMATTER);
    }

    // Create data folder and default text files if missing or empty
    public void createFiles() throws IOException {
        File folder = studentsFile.getParentFile();
        if (folder != null && !folder.exists()) {
            folder.mkdirs();
        }

        initFile(studentsFile, new String[] { studentHeader });
        initFile(resultsFile, new String[] { resultHeader });
        initFile(subjectsFile, new String[] {
            "code|name",
            "SUB1|Mathematics",
            "SUB2|Physics",
            "SUB3|Computer Science",
            "SUB4|English",
            "SUB5|Electronics"
        });
        initFile(gradeRulesFile, new String[] {
            "grade|minAverage|remark",
            "PASS_MARK|40.0|Minimum mark per subject",
            "A+|90.0|PASS",
            "A|80.0|PASS",
            "B+|70.0|PASS",
            "B|60.0|PASS",
            "C|50.0|PASS",
            "D|40.0|PASS",
            "F|0.0|FAIL"
        });
        initFile(activityLogFile, new String[] { activityLogHeader });
    }

    private void initFile(File file, String[] lines) throws IOException {
        if (file.exists() && file.length() > 0) {
            return;
        }
        FileWriter writer = new FileWriter(file);
        for (int i = 0; i < lines.length; i++) {
            writer.write(lines[i] + System.lineSeparator());
        }
        writer.close();
    }

    public String[] loadSubjects() throws IOException {
        String[] subjects = { "Mathematics", "Physics", "Computer Science", "English", "Electronics" };
        if (!subjectsFile.exists() || subjectsFile.length() == 0) {
            return subjects;
        }

        BufferedReader reader = new BufferedReader(new FileReader(subjectsFile));
        String line;
        int index = 0;
        while ((line = reader.readLine()) != null && index < 5) {
            String[] parts = line.trim().split("\\|", -1);
            if (parts.length == 2 && !parts[0].equals("code") && !parts[1].trim().isEmpty()) {
                subjects[index] = parts[1].trim();
                index++;
            }
        }
        reader.close();
        return subjects;
    }

    // Loads passing grade cutoffs and returns the minimum pass mark per subject
    public double loadGradeRules(ArrayList<String> gradeNames, ArrayList<Double> gradeMins) throws IOException {
        double passMark = 40;
        if (!gradeRulesFile.exists() || gradeRulesFile.length() == 0) {
            return passMark;
        }

        BufferedReader reader = new BufferedReader(new FileReader(gradeRulesFile));
        String line;
        while ((line = reader.readLine()) != null) {
            String[] parts = line.trim().split("\\|", -1);
            if (parts.length != 3 || parts[0].equals("grade") || !isDouble(parts[1].trim())) {
                continue;
            }
            if (parts[0].trim().equalsIgnoreCase("PASS_MARK")) {
                passMark = Double.parseDouble(parts[1].trim());
            } else if (!parts[2].trim().equalsIgnoreCase("FAIL")) {
                gradeNames.add(parts[0].trim());
                gradeMins.add(Double.parseDouble(parts[1].trim()));
            }
        }
        reader.close();
        return passMark;
    }

    public ArrayList<Student> loadStudents() throws IOException {
        ArrayList<Student> students = new ArrayList<Student>();
        if (!studentsFile.exists() || studentsFile.length() == 0) {
            return students;
        }

        BufferedReader reader = new BufferedReader(new FileReader(studentsFile));
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.equals(studentHeader) || line.equals(legacyStudentHeader)) {
                continue;
            }
            String[] parts = line.split("\\|", -1);
            if ((parts.length != 6 && parts.length != 7) || parts[0].trim().isEmpty()
                    || !isInt(parts[3].trim()) || parts[3].trim().length() > 9) {
                continue;
            }
            int year = Integer.parseInt(parts[3].trim());
            if (year >= 1 && year <= 4 && !parts[1].trim().isEmpty() && !parts[2].trim().isEmpty()) {
                String createdAt = (parts.length == 7 && !parts[6].trim().isEmpty()) ? parts[6].trim() : "N/A";
                Student student = new Student(parts[0], parts[1], parts[2], year, parts[4], parts[5], createdAt);
                students.add(student);
            }
        }
        reader.close();
        return students;
    }

    private boolean endsWithNewline(File file) throws IOException {
        if (!file.exists() || file.length() == 0) {
            return true;
        }
        RandomAccessFile raf = new RandomAccessFile(file, "r");
        raf.seek(file.length() - 1);
        int lastByte = raf.read();
        raf.close();
        return lastByte == '\n';
    }

    public void appendStudent(Student student) throws IOException {
        initFile(studentsFile, new String[] { studentHeader });
        boolean needNewline = !endsWithNewline(studentsFile);
        FileWriter writer = new FileWriter(studentsFile, true);
        if (needNewline) {
            writer.write(System.lineSeparator());
        }
        writer.write(makeStudentLine(student) + System.lineSeparator());
        writer.close();
    }

    public void saveStudents(ArrayList<Student> students) throws IOException {
        FileWriter writer = new FileWriter(studentsFile);
        writer.write(studentHeader + System.lineSeparator());
        for (int i = 0; i < students.size(); i++) {
            writer.write(makeStudentLine(students.get(i)) + System.lineSeparator());
        }
        writer.close();
    }

    public ArrayList<ExamResult> loadResults() throws IOException {
        ArrayList<ExamResult> results = new ArrayList<ExamResult>();
        if (!resultsFile.exists() || resultsFile.length() == 0) {
            return results;
        }

        BufferedReader reader = new BufferedReader(new FileReader(resultsFile));
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.equals(resultHeader)) {
                continue;
            }
            String[] parts = line.split("\\|", -1);
            if (parts.length != 7 || parts[0].trim().isEmpty() || !isInt(parts[1].trim()) || parts[1].trim().length() > 9) {
                continue;
            }
            int examNo = Integer.parseInt(parts[1].trim());
            if (examNo != 1 && examNo != 2) {
                continue;
            }

            double[] marks = new double[5];
            boolean validMarks = true;
            for (int i = 0; i < 5; i++) {
                String text = parts[2 + i].trim();
                if (!isDouble(text)) {
                    validMarks = false;
                    break;
                }
                marks[i] = Double.parseDouble(text);
                if (marks[i] < 0 || marks[i] > 100) {
                    validMarks = false;
                    break;
                }
            }
            if (validMarks) {
                results.add(new ExamResult(parts[0], examNo, marks));
            }
        }
        reader.close();
        return results;
    }

    public void appendResult(ExamResult result) throws IOException {
        initFile(resultsFile, new String[] { resultHeader });
        FileWriter writer = new FileWriter(resultsFile, true);
        writer.write(makeResultLine(result) + System.lineSeparator());
        writer.close();
    }

    public void saveResults(ArrayList<ExamResult> results) throws IOException {
        FileWriter writer = new FileWriter(resultsFile);
        writer.write(resultHeader + System.lineSeparator());
        for (int i = 0; i < results.size(); i++) {
            writer.write(makeResultLine(results.get(i)) + System.lineSeparator());
        }
        writer.close();
    }

    // Append a timestamped action record using FileWriter and java.time
    public void logActivity(String action, String details) throws IOException {
        initFile(activityLogFile, new String[] { activityLogHeader });
        FileWriter writer = new FileWriter(activityLogFile, true);
        writer.write(getCurrentDateTime() + "|" + action + "|" + details + System.lineSeparator());
        writer.close();
    }

    private String makeStudentLine(Student student) {
        return student.getStudentId() + "|" + student.getName() + "|" + student.getBranch()
            + "|" + student.getYear() + "|" + student.getSection() + "|" + student.getContact()
            + "|" + student.getCreatedAt();
    }

    private String makeResultLine(ExamResult result) {
        String line = result.getStudentId() + "|" + result.getExamNo();
        for (int i = 0; i < 5; i++) {
            line = line + "|" + result.getMark(i);
        }
        return line;
    }

    // Manual digit check so we do not need try/catch
    public static boolean isInt(String text) {
        if (text.isEmpty()) {
            return false;
        }
        int start = 0;
        if (text.charAt(0) == '-') {
            if (text.length() == 1) {
                return false;
            }
            start = 1;
        }
        for (int i = start; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch < '0' || ch > '9') {
                return false;
            }
        }
        return true;
    }

    public static boolean isDouble(String text) {
        if (text.isEmpty()) {
            return false;
        }
        int start = 0;
        if (text.charAt(0) == '-') {
            if (text.length() == 1) {
                return false;
            }
            start = 1;
        }
        boolean seenDot = false;
        int digitCount = 0;
        for (int i = start; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '.') {
                if (seenDot) {
                    return false;
                }
                seenDot = true;
            } else if (ch >= '0' && ch <= '9') {
                digitCount++;
            } else {
                return false;
            }
        }
        return digitCount > 0;
    }
}
