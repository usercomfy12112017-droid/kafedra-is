package ua.ntu.dept.dao.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import ua.ntu.dept.dao.AssignmentDao;
import ua.ntu.dept.model.Assignment;

/**
 * JDBC-реалізація {@link AssignmentDao}.
 */
public class JdbcAssignmentDao extends JdbcSupport implements AssignmentDao {

    static final String SELECT =
            "SELECT ta.id, ta.teacher_id, t.full_name AS teacher_name, ta.discipline_id, "
            + "d.name AS discipline_name, ta.group_id, g.name AS group_name "
            + "FROM teaching_assignment ta "
            + "JOIN teacher t ON t.id = ta.teacher_id "
            + "JOIN discipline d ON d.id = ta.discipline_id "
            + "JOIN student_group g ON g.id = ta.group_id ";

    static final String FIND_ALL = SELECT + "ORDER BY g.name, d.name";
    static final String FIND_BY_TEACHER = SELECT + "WHERE ta.teacher_id = ? ORDER BY g.name, d.name";
    static final String FIND_BY_ID = SELECT + "WHERE ta.id = ?";
    static final String INSERT =
            "INSERT INTO teaching_assignment (teacher_id, discipline_id, group_id) VALUES (?, ?, ?)";
    static final String DELETE = "DELETE FROM teaching_assignment WHERE id = ?";

    public JdbcAssignmentDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public List<Assignment> findAll() {
        return queryList(FIND_ALL, NO_PARAMS, JdbcAssignmentDao::map);
    }

    @Override
    public List<Assignment> findByTeacher(long teacherId) {
        return queryList(FIND_BY_TEACHER, ps -> ps.setLong(1, teacherId), JdbcAssignmentDao::map);
    }

    @Override
    public Optional<Assignment> findById(long id) {
        return queryOne(FIND_BY_ID, ps -> ps.setLong(1, id), JdbcAssignmentDao::map);
    }

    @Override
    public long create(Assignment a) {
        return insertReturningId(INSERT, ps -> {
            ps.setLong(1, a.getTeacherId());
            ps.setLong(2, a.getDisciplineId());
            ps.setLong(3, a.getGroupId());
        });
    }

    @Override
    public void delete(long id) {
        executeUpdate(DELETE, ps -> ps.setLong(1, id));
    }

    private static Assignment map(ResultSet rs) throws SQLException {
        Assignment a = new Assignment();
        a.setId(rs.getLong("id"));
        a.setTeacherId(rs.getLong("teacher_id"));
        a.setTeacherName(rs.getString("teacher_name"));
        a.setDisciplineId(rs.getLong("discipline_id"));
        a.setDisciplineName(rs.getString("discipline_name"));
        a.setGroupId(rs.getLong("group_id"));
        a.setGroupName(rs.getString("group_name"));
        return a;
    }
}
