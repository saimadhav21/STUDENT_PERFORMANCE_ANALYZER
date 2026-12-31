import java.util.ArrayList;

public class AnalysisManager {
    private StudentManager studentManager;
    private MarksManager marksManager;
    private double passMark;
    private ArrayList<String> gradeNames;
    private ArrayList<Double> gradeMins;

    public AnalysisManager(
            StudentManager studentManager,
            MarksManager marksManager,
            double passMark,
            ArrayList<String> gradeNames,
            ArrayList<Double> gradeMins) {
        this.studentManager = studentManager;
        this.marksManager = marksManager;
        this.passMark = passMark;
        this.gradeNames = gradeNames;
        this.gradeMins = gradeMins;
    }

    public double getPassMark() {
        return passMark;
    }

    // Student must clear pass mark in every subject
    public boolean isPassed(ExamResult result) {
        for (int i = 0; i < 5; i++) {
            if (result.getMark(i) < passMark) {
                return false;
            }
        }
        return true;
    }

    public String getGrade(ExamResult result) {
        if (!isPassed(result)) {
            return "F";
        }
        double average = result.getAverage();
        String grade = "D";
        double bestCutoff = -1;
        for (int i = 0; i < gradeNames.size(); i++) {
            double cutoff = gradeMins.get(i);
            if (average >= cutoff && cutoff > bestCutoff) {
                bestCutoff = cutoff;
                grade = gradeNames.get(i);
            }
        }
        return grade;
    }

    public ArrayList<ExamResult> getValid(int examNo) {
        ArrayList<ExamResult> allResults = marksManager.getByExam(examNo);
        ArrayList<ExamResult> valid = new ArrayList<ExamResult>();
        for (int i = 0; i < allResults.size(); i++) {
            ExamResult result = allResults.get(i);
            if (studentManager.find(result.getStudentId()) != null) {
                valid.add(result);
            }
        }
        return valid;
    }

    // Bubble sort on a copy so original loaded order stays unchanged
    public ArrayList<ExamResult> sortDesc(ArrayList<ExamResult> input) {
        ArrayList<ExamResult> sorted = new ArrayList<ExamResult>(input);
        for (int i = 0; i < sorted.size() - 1; i++) {
            for (int j = 0; j < sorted.size() - 1 - i; j++) {
                ExamResult first = sorted.get(j);
                ExamResult second = sorted.get(j + 1);
                boolean shouldSwap = false;
                if (first.getTotal() < second.getTotal()) {
                    shouldSwap = true;
                } else if (first.getTotal() == second.getTotal()) {
                    if (first.getStudentId().compareToIgnoreCase(second.getStudentId()) > 0) {
                        shouldSwap = true;
                    }
                }
                if (shouldSwap) {
                    sorted.set(j, second);
                    sorted.set(j + 1, first);
                }
            }
        }
        return sorted;
    }

    // Competition ranking: equal totals share the same rank (e.g. 1, 1, 3)
    public int getRank(ArrayList<ExamResult> sorted, String studentId) {
        int rank = 0;
        double previousTotal = -1;
        for (int i = 0; i < sorted.size(); i++) {
            ExamResult result = sorted.get(i);
            if (i == 0 || result.getTotal() != previousTotal) {
                rank = i + 1;
                previousTotal = result.getTotal();
            }
            if (result.getStudentId().equalsIgnoreCase(studentId)) {
                return rank;
            }
        }
        return -1;
    }

    public int getClassRank(String studentId, int examNo) {
        ArrayList<ExamResult> sorted = sortDesc(getValid(examNo));
        return getRank(sorted, studentId);
    }

    public int getBranchRank(String studentId, int examNo) {
        Student student = studentManager.find(studentId);
        if (student == null) {
            return -1;
        }
        ArrayList<ExamResult> branchResults = getBranchResults(student.getBranch(), examNo);
        return getRank(branchResults, studentId);
    }

    public double getClassAvg(int examNo) {
        ArrayList<ExamResult> list = getValid(examNo);
        if (list.isEmpty()) {
            return -1;
        }
        double sum = 0;
        for (int i = 0; i < list.size(); i++) {
            sum = sum + list.get(i).getAverage();
        }
        return sum / list.size();
    }

    public double[] getSubjectAvgs(int examNo) {
        double[] averages = new double[5];
        ArrayList<ExamResult> list = getValid(examNo);
        if (list.isEmpty()) {
            averages[0] = -1;
            return averages;
        }
        for (int sub = 0; sub < 5; sub++) {
            double sum = 0;
            for (int i = 0; i < list.size(); i++) {
                sum = sum + list.get(i).getMark(sub);
            }
            averages[sub] = sum / list.size();
        }
        return averages;
    }

    public ArrayList<ExamResult> getTop5(int examNo) {
        ArrayList<ExamResult> sorted = sortDesc(getValid(examNo));
        ArrayList<ExamResult> top = new ArrayList<ExamResult>();
        for (int i = 0; i < sorted.size() && i < 5; i++) {
            top.add(sorted.get(i));
        }
        return top;
    }

    public ArrayList<Integer> getExtremeSubjects(double[] averages, boolean findMax) {
        double target = averages[0];
        for (int i = 1; i < 5; i++) {
            if (findMax && averages[i] > target) {
                target = averages[i];
            }
            if (!findMax && averages[i] < target) {
                target = averages[i];
            }
        }
        ArrayList<Integer> indices = new ArrayList<Integer>();
        for (int i = 0; i < 5; i++) {
            if (averages[i] == target) {
                indices.add(i);
            }
        }
        return indices;
    }

    public ArrayList<String> getBranches() {
        ArrayList<Student> students = studentManager.getAll();
        ArrayList<String> branches = new ArrayList<String>();
        for (int i = 0; i < students.size(); i++) {
            String branch = students.get(i).getBranch();
            if (!branches.contains(branch)) {
                branches.add(branch);
            }
        }
        for (int i = 0; i < branches.size() - 1; i++) {
            for (int j = 0; j < branches.size() - 1 - i; j++) {
                if (branches.get(j).compareToIgnoreCase(branches.get(j + 1)) > 0) {
                    String temp = branches.get(j);
                    branches.set(j, branches.get(j + 1));
                    branches.set(j + 1, temp);
                }
            }
        }
        return branches;
    }

    public ArrayList<ExamResult> getBranchResults(String branch, int examNo) {
        ArrayList<ExamResult> valid = getValid(examNo);
        ArrayList<ExamResult> branchResults = new ArrayList<ExamResult>();
        for (int i = 0; i < valid.size(); i++) {
            ExamResult result = valid.get(i);
            Student student = studentManager.find(result.getStudentId());
            if (student != null && student.getBranch().equalsIgnoreCase(branch)) {
                branchResults.add(result);
            }
        }
        return sortDesc(branchResults);
    }

    public ArrayList<ExamResult> getToppers(int examNo, int subjectIndex) {
        ArrayList<ExamResult> valid = getValid(examNo);
        ArrayList<ExamResult> toppers = new ArrayList<ExamResult>();
        double highest = valid.get(0).getMark(subjectIndex);
        for (int i = 1; i < valid.size(); i++) {
            if (valid.get(i).getMark(subjectIndex) > highest) {
                highest = valid.get(i).getMark(subjectIndex);
            }
        }
        for (int i = 0; i < valid.size(); i++) {
            if (valid.get(i).getMark(subjectIndex) == highest) {
                toppers.add(valid.get(i));
            }
        }
        return toppers;
    }

    public String trend(double difference) {
        if (difference > 0) {
            return "Improved";
        }
        if (difference < 0) {
            return "Declined";
        }
        return "Unchanged";
    }
}
