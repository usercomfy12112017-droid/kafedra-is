package ua.ntu.dept.model;

/**
 * Відомість групи з дисципліни: група, дисципліна, закріплення (може бути null) і рядки студентів.
 */
public class Gradebook {

    private StudentGroup group;
    private Discipline discipline;
    private Assignment assignment;
    private java.util.List<SheetRow> rows;

    public Gradebook() {
    }

    public StudentGroup getGroup() {
        return group;
    }

    public void setGroup(StudentGroup group) {
        this.group = group;
    }

    public Discipline getDiscipline() {
        return discipline;
    }

    public void setDiscipline(Discipline discipline) {
        this.discipline = discipline;
    }

    public Assignment getAssignment() {
        return assignment;
    }

    public void setAssignment(Assignment assignment) {
        this.assignment = assignment;
    }

    public java.util.List<SheetRow> getRows() {
        return rows;
    }

    public void setRows(java.util.List<SheetRow> rows) {
        this.rows = rows;
    }
}
