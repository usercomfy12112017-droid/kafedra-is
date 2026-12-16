package ua.ntu.dept.model;

import java.time.LocalDate;
import java.util.Date;

/**
 * Рядок успішності студента (оцінка з дисципліни).
 */
public class GradeRow {

    private Long disciplineId;
    private String disciplineName;
    private int credits;
    private ControlType controlType;
    private int semester;
    private int score;
    private LocalDate gradeDate;
    private String teacherName;
    private String note;

    public GradeRow() {
    }

    public Long getDisciplineId() {
        return disciplineId;
    }

    public void setDisciplineId(Long disciplineId) {
        this.disciplineId = disciplineId;
    }

    public String getDisciplineName() {
        return disciplineName;
    }

    public void setDisciplineName(String disciplineName) {
        this.disciplineName = disciplineName;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public ControlType getControlType() {
        return controlType;
    }

    public void setControlType(ControlType controlType) {
        this.controlType = controlType;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public LocalDate getGradeDate() {
        return gradeDate;
    }

    public void setGradeDate(LocalDate gradeDate) {
        this.gradeDate = gradeDate;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getEcts() {
        return GradeScale.ects(score);
    }

    public String getNational() {
        return GradeScale.national(score, controlType);
    }

    public boolean isPassed() {
        return GradeScale.passed(score);
    }

    /** Дата у форматі java.util.Date для тегу fmt:formatDate. */
    public Date getGradeDateUtil() {
        return GradeScale.toDate(gradeDate);
    }
}
