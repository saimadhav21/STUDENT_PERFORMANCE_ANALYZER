public class Student {
    private String studentId;
    private String name;
    private String branch;
    private int year;
    private String section;
    private String contact;
    private String createdAt;

    public Student(String studentId, String name, String branch, int year, String section, String contact) {
        this(studentId, name, branch, year, section, contact, FileManager.getCurrentDateTime());
    }

    public Student(String studentId, String name, String branch, int year, String section, String contact, String createdAt) {
        this.studentId = studentId.trim();
        this.name = name.trim();
        this.branch = branch.trim().toUpperCase();
        this.year = year;
        this.section = section.trim().toUpperCase();
        this.contact = contact.trim();
        if (createdAt == null || createdAt.trim().isEmpty()) {
            this.createdAt = "N/A";
        } else {
            this.createdAt = createdAt.trim();
        }
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getBranch() {
        return branch;
    }

    public int getYear() {
        return year;
    }

    public String getSection() {
        return section;
    }

    public String getContact() {
        return contact;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setName(String name) {
        this.name = name.trim();
    }

    public void setBranch(String branch) {
        this.branch = branch.trim().toUpperCase();
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setSection(String section) {
        this.section = section.trim().toUpperCase();
    }

    public void setContact(String contact) {
        this.contact = contact.trim();
    }
}
