import java.io.IOException;
import java.util.ArrayList;

public class MarksManager {
    private ArrayList<ExamResult> results;
    private String[] subjects;
    private FileManager fileManager;

    public MarksManager(FileManager fileManager) throws IOException {
        this.fileManager = fileManager;
        this.subjects = fileManager.loadSubjects();
        this.results = fileManager.loadResults();
    }

    public String[] getSubjects() {
        return subjects;
    }

    public ArrayList<ExamResult> getAll() {
        return results;
    }

    public ExamResult find(String studentId, int examNo) {
        String target = studentId.trim();
        for (int i = 0; i < results.size(); i++) {
            ExamResult result = results.get(i);
            if (result.getExamNo() == examNo && result.getStudentId().equalsIgnoreCase(target)) {
                return result;
            }
        }
        return null;
    }

    public ArrayList<ExamResult> getByExam(int examNo) {
        ArrayList<ExamResult> examResults = new ArrayList<ExamResult>();
        for (int i = 0; i < results.size(); i++) {
            ExamResult result = results.get(i);
            if (result.getExamNo() == examNo) {
                examResults.add(result);
            }
        }
        return examResults;
    }

    public void saveMarks(String studentId, int examNo, double[] marks) throws IOException {
        ExamResult existing = find(studentId, examNo);
        if (existing == null) {
            ExamResult newResult = new ExamResult(studentId, examNo, marks);
            results.add(newResult);
            fileManager.appendResult(newResult);
        } else {
            existing.setMarks(marks);
            fileManager.saveResults(results);
        }
    }

    public void updateOne(ExamResult result, int subjectIndex, double newMark) throws IOException {
        result.setMark(subjectIndex, newMark);
        fileManager.saveResults(results);
    }

    public void deleteForStudent(String studentId) throws IOException {
        ArrayList<ExamResult> remaining = new ArrayList<ExamResult>();
        for (int i = 0; i < results.size(); i++) {
            ExamResult result = results.get(i);
            if (!result.getStudentId().equalsIgnoreCase(studentId)) {
                remaining.add(result);
            }
        }
        if (remaining.size() != results.size()) {
            results = remaining;
            fileManager.saveResults(results);
        }
    }
}
