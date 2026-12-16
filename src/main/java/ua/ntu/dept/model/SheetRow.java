package ua.ntu.dept.model;

import java.time.LocalDate;
import java.util.Date;

/**
 * Рядок відомості групи з дисципліни. Якщо оцінку не виставлено, score = null.
 */
public class SheetRow {

    private Long studentId;
    private String studentName;
    private String recordBookNo;
    private Integer score;
    private LocalDate gradeDate;
    private String note;

    public SheetRow() {
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRecordBookNo() {
        return recordBookNo;
    }

    public void setRecordBookNo(String recordBookNo) {
        this.recordBookNo = recordBookNo;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public LocalDate getGradeDate() {
        return gradeDate;
    }

    public void setGradeDate(LocalDate gradeDate) {
        this.gradeDate = gradeDate;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public boolean isGraded() {
        return score != null;
    }

    public String getEcts() {
        return score == null ? "" : GradeScale.ects(score);
    }

    public boolean isPassed() {
        return score != null && GradeScale.passed(score);
    }

    public Date getGradeDateUtil() {
        return GradeScale.toDate(gradeDate);
    }
}
