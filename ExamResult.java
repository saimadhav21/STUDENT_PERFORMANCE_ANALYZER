public class ExamResult {
    public static int SUBJECT_COUNT = 5;

    private String studentId;
    private int examNo;
    private double[] marks;

    public ExamResult(String studentId, int examNo, double[] inputMarks) {
        this.studentId = studentId.trim();
        this.examNo = examNo;
        this.marks = new double[SUBJECT_COUNT];
        for (int i = 0; i < SUBJECT_COUNT; i++) {
            marks[i] = inputMarks[i];
        }
    }

    public String getStudentId() {
        return studentId;
    }

    public int getExamNo() {
        return examNo;
    }

    public double getMark(int index) {
        return marks[index];
    }

    public void setMark(int index, double mark) {
        marks[index] = mark;
    }

    public void setMarks(double[] newMarks) {
        for (int i = 0; i < SUBJECT_COUNT; i++) {
            marks[i] = newMarks[i];
        }
    }

    public double getTotal() {
        double sum = 0;
        for (int i = 0; i < SUBJECT_COUNT; i++) {
            sum = sum + marks[i];
        }
        return sum;
    }

    public double getAverage() {
        return getTotal() / SUBJECT_COUNT;
    }
}
