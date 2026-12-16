package ua.ntu.dept.dao.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import ua.ntu.dept.dao.GroupDao;
import ua.ntu.dept.model.StudentGroup;

/**
 * JDBC-реалізація {@link GroupDao}.
 */
public class JdbcGroupDao extends JdbcSupport implements GroupDao {

    static final String FIND_ALL = "SELECT id, name, course, specialty FROM student_group ORDER BY name";
    static final String FIND_BY_ID = "SELECT id, name, course, specialty FROM student_group WHERE id = ?";
    static final String INSERT = "INSERT INTO student_group (name, course, specialty) VALUES (?, ?, ?)";
    static final String UPDATE = "UPDATE student_group SET name = ?, course = ?, specialty = ? WHERE id = ?";
    static final String DELETE = "DELETE FROM student_group WHERE id = ?";

    public JdbcGroupDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public List<StudentGroup> findAll() {
        return queryList(FIND_ALL, NO_PARAMS, JdbcGroupDao::map);
    }

    @Override
    public Optional<StudentGroup> findById(long id) {
        return queryOne(FIND_BY_ID, ps -> ps.setLong(1, id), JdbcGroupDao::map);
    }

    @Override
    public long create(StudentGroup g) {
        return insertReturningId(INSERT, ps -> {
            ps.setString(1, g.getName());
            ps.setInt(2, g.getCourse());
            ps.setString(3, g.getSpecialty());
        });
    }

    @Override
    public void update(StudentGroup g) {
        executeUpdate(UPDATE, ps -> {
            ps.setString(1, g.getName());
            ps.setInt(2, g.getCourse());
            ps.setString(3, g.getSpecialty());
            ps.setLong(4, g.getId());
        });
    }

    @Override
    public void delete(long id) {
        executeUpdate(DELETE, ps -> ps.setLong(1, id));
    }

    private static StudentGroup map(ResultSet rs) throws SQLException {
        StudentGroup g = new StudentGroup();
        g.setId(rs.getLong("id"));
        g.setName(rs.getString("name"));
        g.setCourse(rs.getInt("course"));
        g.setSpecialty(rs.getString("specialty"));
        return g;
    }
}
