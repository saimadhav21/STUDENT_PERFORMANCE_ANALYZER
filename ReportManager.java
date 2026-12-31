import java.util.ArrayList;

public class ReportManager {
    private StudentManager studentManager;
    private MarksManager marksManager;
    private AnalysisManager analysis;

    public ReportManager(StudentManager studentManager, MarksManager marksManager, AnalysisManager analysis) {
        this.studentManager = studentManager;
        this.marksManager = marksManager;
        this.analysis = analysis;
    }

    private double roundTwo(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private String getStatus(ExamResult result) {
        if (analysis.isPassed(result)) {
            return "PASS";
        }
        return "FAIL";
    }

    public void showAll(int examNo) {
        ArrayList<Student> students = studentManager.getAll();
        if (students.isEmpty()) {
            System.out.println("No students added yet.");
            return;
        }
        System.out.println("\n=== All Students (Exam " + examNo + ") ===");
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            ExamResult result = marksManager.find(student.getStudentId(), examNo);
            if (result == null) {
                System.out.println(student.getStudentId() + " | " + student.getName()
                    + " | " + student.getBranch() + " | Marks pending"
                    + " | Created: " + student.getCreatedAt());
            } else {
                System.out.println(student.getStudentId() + " | " + student.getName()
                    + " | " + student.getBranch()
                    + " | Total: " + roundTwo(result.getTotal()) + "/500"
                    + " | Avg: " + roundTwo(result.getAverage()) + "%"
                    + " | Grade: " + analysis.getGrade(result)
                    + " | " + getStatus(result)
                    + " | Created: " + student.getCreatedAt());
            }
        }
    }

    public void showTop5(int examNo) {
        ArrayList<ExamResult> topList = analysis.getTop5(examNo);
        if (topList.isEmpty()) {
            System.out.println("No marks entered for Exam " + examNo + ".");
            return;
        }
        System.out.println("\n=== Top " + topList.size() + " Students (Exam " + examNo + ") ===");
        for (int i = 0; i < topList.size(); i++) {
            ExamResult result = topList.get(i);
            Student student = studentManager.find(result.getStudentId());
            int rank = analysis.getRank(topList, result.getStudentId());
            System.out.println("Rank " + rank + " | " + student.getStudentId()
                + " | " + student.getName() + " | " + student.getBranch()
                + " | Total: " + roundTwo(result.getTotal())
                + " | Avg: " + roundTwo(result.getAverage()) + "%"
                + " | Grade: " + analysis.getGrade(result));
        }
    }

    public void showBelowAvg(int examNo) {
        double classAvg = analysis.getClassAvg(examNo);
        if (classAvg < 0) {
            System.out.println("No marks entered for Exam " + examNo + ".");
            return;
        }
        System.out.println("\n=== Below Class Average (" + roundTwo(classAvg) + "%) ===");
        ArrayList<ExamResult> valid = analysis.getValid(examNo);
        boolean foundAny = false;
        for (int i = 0; i < valid.size(); i++) {
            ExamResult result = valid.get(i);
            if (result.getAverage() < classAvg) {
                Student student = studentManager.find(result.getStudentId());
                System.out.println(student.getStudentId() + " | " + student.getName()
                    + " | Avg: " + roundTwo(result.getAverage()) + "%"
                    + " | Below by: " + roundTwo(classAvg - result.getAverage()));
                foundAny = true;
            }
        }
        if (!foundAny) {
            System.out.println("No students are below the class average.");
        }
    }

    public void showHighLowSubjects(int examNo) {
        double[] averages = analysis.getSubjectAvgs(examNo);
        if (averages[0] < 0) {
            System.out.println("No marks entered for Exam " + examNo + ".");
            return;
        }
        String[] subjects = marksManager.getSubjects();
        System.out.println("\n=== Subject Averages (Exam " + examNo + ") ===");
        for (int i = 0; i < 5; i++) {
            System.out.println(subjects[i] + ": " + roundTwo(averages[i]));
        }
        printSubjectIndices("Highest: ", analysis.getExtremeSubjects(averages, true), subjects, averages);
        printSubjectIndices("Lowest : ", analysis.getExtremeSubjects(averages, false), subjects, averages);
    }

    private void printSubjectIndices(String label, ArrayList<Integer> indices, String[] subjects, double[] averages) {
        System.out.print(label);
        for (int i = 0; i < indices.size(); i++) {
            if (i > 0) {
                System.out.print(", ");
            }
            int subjectIndex = indices.get(i);
            System.out.print(subjects[subjectIndex] + " (" + roundTwo(averages[subjectIndex]) + ")");
        }
        System.out.println();
    }

    public void showBranchRanks(int examNo) {
        ArrayList<String> branches = analysis.getBranches();
        if (branches.isEmpty()) {
            System.out.println("No students added yet.");
            return;
        }
        System.out.println("\n=== Branch-Wise Rankings (Exam " + examNo + ") ===");
        for (int b = 0; b < branches.size(); b++) {
            String branch = branches.get(b);
            ArrayList<ExamResult> list = analysis.getBranchResults(branch, examNo);
            System.out.println("\nBranch: " + branch);
            if (list.isEmpty()) {
                System.out.println("  No marks entered.");
                continue;
            }
            for (int i = 0; i < list.size(); i++) {
                ExamResult result = list.get(i);
                Student student = studentManager.find(result.getStudentId());
                int rank = analysis.getRank(list, result.getStudentId());
                System.out.println("  Rank " + rank + " | " + student.getStudentId()
                    + " | " + student.getName()
                    + " | Total: " + roundTwo(result.getTotal())
                    + " | Grade: " + analysis.getGrade(result));
            }
        }
    }

    public void showSearch(ArrayList<Student> matches, int examNo) {
        if (matches.isEmpty()) {
            System.out.println("No matching student found.");
            return;
        }
        String[] subjects = marksManager.getSubjects();
        for (int i = 0; i < matches.size(); i++) {
            Student student = matches.get(i);
            ExamResult result = marksManager.find(student.getStudentId(), examNo);
            System.out.println("\nID: " + student.getStudentId() + " | " + student.getName()
                + " | " + student.getBranch() + " | Yr " + student.getYear()
                + " Sec " + student.getSection() + " | " + student.getContact()
                + " | Created: " + student.getCreatedAt());
            if (result == null) {
                System.out.println("Marks pending.");
                continue;
            }
            for (int sub = 0; sub < 5; sub++) {
                System.out.println("  " + subjects[sub] + ": " + roundTwo(result.getMark(sub)));
            }
            System.out.println("Total: " + roundTwo(result.getTotal())
                + " | Avg: " + roundTwo(result.getAverage()) + "%"
                + " | Grade: " + analysis.getGrade(result)
                + " | " + getStatus(result));
        }
    }

    public void showToppers(int examNo) {
        if (analysis.getValid(examNo).isEmpty()) {
            System.out.println("No marks entered for Exam " + examNo + ".");
            return;
        }
        String[] subjects = marksManager.getSubjects();
        System.out.println("\n=== Subject Toppers (Exam " + examNo + ") ===");
        for (int sub = 0; sub < 5; sub++) {
            ArrayList<ExamResult> toppers = analysis.getToppers(examNo, sub);
            double highest = toppers.get(0).getMark(sub);
            System.out.print(subjects[sub] + " (" + roundTwo(highest) + "): ");
            for (int i = 0; i < toppers.size(); i++) {
                if (i > 0) {
                    System.out.print(", ");
                }
                Student student = studentManager.find(toppers.get(i).getStudentId());
                System.out.print(student.getName() + " [" + student.getStudentId() + "]");
            }
            System.out.println();
        }
    }

    public void showStats(int examNo) {
        ArrayList<ExamResult> valid = analysis.getValid(examNo);
        System.out.println("\n=== Class Statistics (Exam " + examNo + ") ===");
        System.out.println("Generated On: " + FileManager.getCurrentDateTime());
        System.out.println("Registered: " + studentManager.getAll().size() + " | Evaluated: " + valid.size());
        if (valid.isEmpty()) {
            return;
        }
        int passedCount = 0;
        double highest = valid.get(0).getTotal();
        double lowest = highest;
        for (int i = 0; i < valid.size(); i++) {
            ExamResult result = valid.get(i);
            if (analysis.isPassed(result)) {
                passedCount++;
            }
            if (result.getTotal() > highest) {
                highest = result.getTotal();
            }
            if (result.getTotal() < lowest) {
                lowest = result.getTotal();
            }
        }
        int failedCount = valid.size() - passedCount;
        System.out.println("Passed: " + passedCount + " (" + roundTwo(passedCount * 100.0 / valid.size()) + "%)");
        System.out.println("Failed: " + failedCount + " (" + roundTwo(failedCount * 100.0 / valid.size()) + "%)");
        System.out.println("Highest: " + roundTwo(highest) + " | Lowest: " + roundTwo(lowest)
            + " | Class Avg: " + roundTwo(analysis.getClassAvg(examNo)) + "%");
    }

    public void showCompareOne(Student student) {
        ExamResult exam1 = marksManager.find(student.getStudentId(), 1);
        ExamResult exam2 = marksManager.find(student.getStudentId(), 2);
        if (exam1 == null || exam2 == null) {
            System.out.println("Both Exam 1 and Exam 2 marks are needed.");
            return;
        }
        String[] subjects = marksManager.getSubjects();
        System.out.println("\n=== Compare: " + student.getName() + " ===");
        for (int i = 0; i < 5; i++) {
            double diff = exam2.getMark(i) - exam1.getMark(i);
            System.out.println(subjects[i] + ": " + roundTwo(exam1.getMark(i)) + " -> " + roundTwo(exam2.getMark(i))
                + " (" + roundTwo(diff) + ", " + analysis.trend(diff) + ")");
        }
        double totalDiff = exam2.getTotal() - exam1.getTotal();
        System.out.println("Total: " + roundTwo(exam1.getTotal()) + " -> " + roundTwo(exam2.getTotal())
            + " (" + roundTwo(totalDiff) + ", " + analysis.trend(totalDiff) + ")"
            + " | Grade: " + analysis.getGrade(exam1) + "->" + analysis.getGrade(exam2));
    }

    public void showCompareAll() {
        ArrayList<Student> students = studentManager.getAll();
        int compared = 0;
        int improved = 0;
        int declined = 0;
        int unchanged = 0;

        System.out.println("\n=== Exam 1 vs Exam 2 ===");
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            ExamResult exam1 = marksManager.find(student.getStudentId(), 1);
            ExamResult exam2 = marksManager.find(student.getStudentId(), 2);
            if (exam1 == null || exam2 == null) {
                continue;
            }
            compared++;
            double diff = exam2.getTotal() - exam1.getTotal();
            if (diff > 0) {
                improved++;
            } else if (diff < 0) {
                declined++;
            } else {
                unchanged++;
            }
            System.out.println(student.getStudentId() + " | " + student.getName()
                + " | " + roundTwo(exam1.getTotal()) + " -> " + roundTwo(exam2.getTotal())
                + " (" + roundTwo(diff) + ")"
                + " | " + analysis.getGrade(exam1) + "->" + analysis.getGrade(exam2)
                + " | " + analysis.trend(diff));
        }
        if (compared == 0) {
            System.out.println("No students have marks for both exams yet.");
            return;
        }
        System.out.println("Compared: " + compared + " | Improved: " + improved
            + " | Declined: " + declined + " | Unchanged: " + unchanged);
    }

    public void showReport(Student student, int examNo) {
        ExamResult result = marksManager.find(student.getStudentId(), examNo);
        System.out.println("\n=== REPORT: " + student.getName() + " (" + student.getStudentId() + ") ===");
        System.out.println("Generated On: " + FileManager.getCurrentDateTime());
        System.out.println("Branch: " + student.getBranch() + " | Yr: " + student.getYear()
            + " | Sec: " + student.getSection() + " | Contact: " + student.getContact());
        System.out.println("Created On: " + student.getCreatedAt());
        if (result == null) {
            System.out.println("Marks pending for Exam " + examNo + ".");
            return;
        }
        String[] subjects = marksManager.getSubjects();
        for (int i = 0; i < 5; i++) {
            String subjectResult = "FAIL";
            if (result.getMark(i) >= analysis.getPassMark()) {
                subjectResult = "PASS";
            }
            System.out.println("  " + subjects[i] + ": " + roundTwo(result.getMark(i)) + " (" + subjectResult + ")");
        }
        System.out.println("Total: " + roundTwo(result.getTotal()) + "/500"
            + " | Avg: " + roundTwo(result.getAverage()) + "%"
            + " | Grade: " + analysis.getGrade(result)
            + " | " + getStatus(result));
        System.out.println("Class Rank: " + analysis.getClassRank(student.getStudentId(), examNo)
            + " | Branch Rank: " + analysis.getBranchRank(student.getStudentId(), examNo)
            + " (" + student.getBranch() + ")");
    }
}
