package ua.ntu.dept.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

import ua.ntu.dept.dao.AssignmentDao;
import ua.ntu.dept.dao.DisciplineDao;
import ua.ntu.dept.dao.GradeDao;
import ua.ntu.dept.dao.GroupDao;
import ua.ntu.dept.dao.StudentDao;
import ua.ntu.dept.model.Assignment;
import ua.ntu.dept.model.Discipline;
import ua.ntu.dept.model.Grade;
import ua.ntu.dept.model.GradeRow;
import ua.ntu.dept.model.GradeScale;
import ua.ntu.dept.model.Gradebook;
import ua.ntu.dept.model.GroupStat;
import ua.ntu.dept.model.Student;
import ua.ntu.dept.model.StudentGroup;
import ua.ntu.dept.model.StudentRecord;

/**
 * Виставлення оцінок викладачами, відомості, успішність студентів і звіти.
 */
public class GradeService {

    private static final Pattern SCORE = Pattern.compile("^\\d{1,3}$");

    private final GradeDao gradeDao;
    private final AssignmentDao assignmentDao;
    private final StudentDao studentDao;
    private final DisciplineDao disciplineDao;
    private final GroupDao groupDao;
    private final Clock clock;

    public GradeService(GradeDao gradeDao, AssignmentDao assignmentDao, StudentDao studentDao,
                        DisciplineDao disciplineDao, GroupDao groupDao, Clock clock) {
        this.gradeDao = gradeDao;
        this.assignmentDao = assignmentDao;
        this.studentDao = studentDao;
        this.disciplineDao = disciplineDao;
        this.groupDao = groupDao;
        this.clock = clock;
    }

    /** Дисципліни та групи, закріплені за викладачем. */
    public List<Assignment> assignmentsOf(long teacherId) {
        return assignmentDao.findByTeacher(teacherId);
    }

    /**
     * Журнал оцінок для закріплення. Викладач бачить лише власні закріплення.
     *
     * @throws ForbiddenException якщо закріплення належить іншому викладачеві
     */
    public Gradebook gradebook(long teacherId, long assignmentId) {
        Assignment a = ownedAssignment(teacherId, assignmentId);
        return buildGradebook(a.getGroupId(), a.getDisciplineId(), a);
    }

    /** Відомість групи з дисципліни для адміністратора та викладачів. */
    public Gradebook sheet(long groupId, long disciplineId) {
        return buildGradebook(groupId, disciplineId, null);
    }

    private Gradebook buildGradebook(long groupId, long disciplineId, Assignment assignment) {
        StudentGroup group = groupDao.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Групу не знайдено"));
        Discipline discipline = disciplineDao.findById(disciplineId)
                .orElseThrow(() -> new NotFoundException("Дисципліну не знайдено"));
        Gradebook book = new Gradebook();
        book.setGroup(group);
        book.setDiscipline(discipline);
        book.setAssignment(assignment);
        book.setRows(gradeDao.findSheet(groupId, disciplineId));
        return book;
    }

    /**
     * Виставляє або змінює оцінку студента.
     *
     * @param scoreText оцінка у текстовому вигляді (ціле число 0–100)
     */
    public void saveGrade(long teacherId, long assignmentId, long studentId, String scoreText, String note) {
        Assignment a = ownedAssignment(teacherId, assignmentId);
        Student student = studentDao.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Студента не знайдено"));
        if (student.getGroupId() == null || student.getGroupId() != a.getGroupId().longValue()) {
            throw new ForbiddenException("Студент не належить до групи цього закріплення");
        }
        String trimmed = scoreText == null ? "" : scoreText.trim();
        String cleanNote = note == null ? null : note.trim();
        Check check = new Check()
                .required("score", trimmed, "Оцінка")
                .matches("score", trimmed, SCORE, "Оцінка має бути цілим числом від 0 до 100")
                .maxLength("note", cleanNote, 255, "Примітка");
        check.throwIfAny();
        int score = Integer.parseInt(trimmed);
        new Check().range("score", score, 0, 100, "Оцінка").throwIfAny();

        Grade g = new Grade();
        g.setStudentId(studentId);
        g.setDisciplineId(a.getDisciplineId());
        g.setTeacherId(teacherId);
        g.setScore(score);
        g.setGradeDate(LocalDate.now(clock));
        g.setNote(cleanNote == null || cleanNote.isEmpty() ? null : cleanNote);
        gradeDao.save(g);
    }

    public void deleteGrade(long teacherId, long assignmentId, long studentId) {
        Assignment a = ownedAssignment(teacherId, assignmentId);
        Student student = studentDao.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Студента не знайдено"));
        if (student.getGroupId() == null || student.getGroupId() != a.getGroupId().longValue()) {
            throw new ForbiddenException("Студент не належить до групи цього закріплення");
        }
        gradeDao.delete(studentId, a.getDisciplineId());
    }

    /** Успішність студента: оцінки, середньозважений бал і кількість зароблених кредитів. */
    public StudentRecord studentRecord(long studentId) {
        Student student = studentDao.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Студента не знайдено"));
        List<GradeRow> rows = gradeDao.findByStudent(studentId);
        return buildRecord(student, rows);
    }

    static StudentRecord buildRecord(Student student, List<GradeRow> rows) {
        int totalCredits = 0;
        int earned = 0;
        long weighted = 0;
        for (GradeRow r : rows) {
            totalCredits += r.getCredits();
            weighted += (long) r.getScore() * r.getCredits();
            if (GradeScale.passed(r.getScore())) {
                earned += r.getCredits();
            }
        }
        StudentRecord rec = new StudentRecord();
        rec.setStudent(student);
        rec.setRows(rows);
        rec.setTotalCredits(totalCredits);
        rec.setEarnedCredits(earned);
        rec.setWeightedAverage(totalCredits == 0 ? 0.0 : (double) weighted / totalCredits);
        return rec;
    }

    public List<GroupStat> statistics() {
        return gradeDao.findStatistics();
    }

    private Assignment ownedAssignment(long teacherId, long assignmentId) {
        Assignment a = assignmentDao.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("Закріплення не знайдено"));
        if (a.getTeacherId() == null || a.getTeacherId() != teacherId) {
            throw new ForbiddenException("Це закріплення належить іншому викладачеві");
        }
        return a;
    }
}
