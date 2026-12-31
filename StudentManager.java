import java.io.IOException;
import java.util.ArrayList;

public class StudentManager {
    private ArrayList<Student> students;
    private FileManager fileManager;

    public StudentManager(FileManager fileManager) throws IOException {
        this.fileManager = fileManager;
        this.students = fileManager.loadStudents();
    }

    public ArrayList<Student> getAll() {
        return students;
    }

    public Student find(String studentId) {
        String target = studentId.trim();
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            if (student.getStudentId().equalsIgnoreCase(target)) {
                return student;
            }
        }
        return null;
    }

    public ArrayList<Student> search(String query) {
        ArrayList<Student> matches = new ArrayList<Student>();
        String keyword = query.trim().toLowerCase();
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            boolean idMatch = student.getStudentId().equalsIgnoreCase(keyword);
            boolean nameMatch = student.getName().toLowerCase().contains(keyword);
            if (idMatch || nameMatch) {
                matches.add(student);
            }
        }
        return matches;
    }

    public void add(Student student) throws IOException {
        students.add(student);
        fileManager.appendStudent(student);
    }

    public void save() throws IOException {
        fileManager.saveStudents(students);
    }

    public void delete(Student student, MarksManager marksManager) throws IOException {
        students.remove(student);
        fileManager.saveStudents(students);
        marksManager.deleteForStudent(student.getStudentId());
    }
}
