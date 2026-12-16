package ua.ntu.dept.model;

/**
 * Успішність студента: список оцінок і підсумкові показники.
 */
public class StudentRecord {

    private Student student;
    private java.util.List<GradeRow> rows;
    private double weightedAverage;
    private int earnedCredits;
    private int totalCredits;

    public StudentRecord() {
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public java.util.List<GradeRow> getRows() {
        return rows;
    }

    public void setRows(java.util.List<GradeRow> rows) {
        this.rows = rows;
    }

    public double getWeightedAverage() {
        return weightedAverage;
    }

    public void setWeightedAverage(double weightedAverage) {
        this.weightedAverage = weightedAverage;
    }

    public int getEarnedCredits() {
        return earnedCredits;
    }

    public void setEarnedCredits(int earnedCredits) {
        this.earnedCredits = earnedCredits;
    }

    public int getTotalCredits() {
        return totalCredits;
    }

    public void setTotalCredits(int totalCredits) {
        this.totalCredits = totalCredits;
    }
}
