package ua.ntu.dept.dao.jdbc;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import javax.sql.DataSource;

import ua.ntu.dept.dao.GradeDao;
import ua.ntu.dept.model.ControlType;
import ua.ntu.dept.model.Grade;
import ua.ntu.dept.model.GradeRow;
import ua.ntu.dept.model.GroupStat;
import ua.ntu.dept.model.SheetRow;

/**
 * JDBC-реалізація {@link GradeDao}.
 */
public class JdbcGradeDao extends JdbcSupport implements GradeDao {

    static final String FIND_BY_STUDENT =
            "SELECT d.id AS discipline_id, d.name AS discipline_name, d.credits, d.control_type, d.semester, "
            + "g.score, g.grade_date, t.full_name AS teacher_name, g.note "
            + "FROM grade g "
            + "JOIN discipline d ON d.id = g.discipline_id "
            + "JOIN teacher t ON t.id = g.teacher_id "
            + "WHERE g.student_id = ? ORDER BY d.semester, d.name";

    static final String FIND_SHEET =
            "SELECT s.id AS student_id, s.full_name, s.record_book_no, g.score, g.grade_date, g.note "
            + "FROM student s "
            + "LEFT JOIN grade g ON g.student_id = s.id AND g.discipline_id = ? "
            + "WHERE s.group_id = ? ORDER BY s.full_name";

    static final String UPSERT =
            "INSERT INTO grade (student_id, discipline_id, teacher_id, score, grade_date, note) "
            + "VALUES (?, ?, ?, ?, ?, ?) "
            + "ON CONFLICT (student_id, discipline_id) DO UPDATE SET "
            + "teacher_id = EXCLUDED.teacher_id, score = EXCLUDED.score, "
            + "grade_date = EXCLUDED.grade_date, note = EXCLUDED.note";

    static final String DELETE = "DELETE FROM grade WHERE student_id = ? AND discipline_id = ?";

    static final String STATISTICS =
            "SELECT sg.name AS group_name, d.name AS discipline_name, COUNT(s.id) AS student_count, "
            + "COUNT(g.id) AS graded_count, COALESCE(AVG(g.score), 0) AS avg_score, "
            + "COUNT(CASE WHEN g.score < 60 THEN 1 END) AS failed_count "
            + "FROM teaching_assignment ta "
            + "JOIN student_group sg ON sg.id = ta.group_id "
            + "JOIN discipline d ON d.id = ta.discipline_id "
            + "JOIN student s ON s.group_id = sg.id "
            + "LEFT JOIN grade g ON g.student_id = s.id AND g.discipline_id = d.id "
            + "GROUP BY sg.name, d.name ORDER BY sg.name, d.name";

    public JdbcGradeDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public List<GradeRow> findByStudent(long studentId) {
        return queryList(FIND_BY_STUDENT, ps -> ps.setLong(1, studentId), rs -> {
            GradeRow r = new GradeRow();
            r.setDisciplineId(rs.getLong("discipline_id"));
            r.setDisciplineName(rs.getString("discipline_name"));
            r.setCredits(rs.getInt("credits"));
            r.setControlType(ControlType.valueOf(rs.getString("control_type")));
            r.setSemester(rs.getInt("semester"));
            r.setScore(rs.getInt("score"));
            r.setGradeDate(toLocalDate(rs.getDate("grade_date")));
            r.setTeacherName(rs.getString("teacher_name"));
            r.setNote(rs.getString("note"));
            return r;
        });
    }

    @Override
    public List<SheetRow> findSheet(long groupId, long disciplineId) {
        return queryList(FIND_SHEET, ps -> {
            ps.setLong(1, disciplineId);
            ps.setLong(2, groupId);
        }, JdbcGradeDao::mapSheet);
    }

    private static SheetRow mapSheet(ResultSet rs) throws SQLException {
        SheetRow r = new SheetRow();
        r.setStudentId(rs.getLong("student_id"));
        r.setStudentName(rs.getString("full_name"));
        r.setRecordBookNo(rs.getString("record_book_no"));
        int score = rs.getInt("score");
        r.setScore(rs.wasNull() ? null : score);
        r.setGradeDate(toLocalDate(rs.getDate("grade_date")));
        r.setNote(rs.getString("note"));
        return r;
    }

    @Override
    public void save(Grade g) {
        executeUpdate(UPSERT, ps -> {
            ps.setLong(1, g.getStudentId());
            ps.setLong(2, g.getDisciplineId());
            ps.setLong(3, g.getTeacherId());
            ps.setInt(4, g.getScore());
            ps.setDate(5, Date.valueOf(g.getGradeDate() == null ? LocalDate.now() : g.getGradeDate()));
            setNullableString(ps, 6, g.getNote());
        });
    }

    @Override
    public void delete(long studentId, long disciplineId) {
        executeUpdate(DELETE, ps -> {
            ps.setLong(1, studentId);
            ps.setLong(2, disciplineId);
        });
    }

    @Override
    public List<GroupStat> findStatistics() {
        return queryList(STATISTICS, NO_PARAMS, rs -> {
            GroupStat s = new GroupStat();
            s.setGroupName(rs.getString("group_name"));
            s.setDisciplineName(rs.getString("discipline_name"));
            s.setStudentCount(rs.getInt("student_count"));
            s.setGradedCount(rs.getInt("graded_count"));
            s.setAvgScore(rs.getDouble("avg_score"));
            s.setFailedCount(rs.getInt("failed_count"));
            return s;
        });
    }

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }
}
