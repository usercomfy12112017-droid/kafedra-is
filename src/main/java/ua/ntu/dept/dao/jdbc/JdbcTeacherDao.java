package ua.ntu.dept.dao.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import ua.ntu.dept.dao.TeacherDao;
import ua.ntu.dept.model.Teacher;

/**
 * JDBC-реалізація {@link TeacherDao}.
 */
public class JdbcTeacherDao extends JdbcSupport implements TeacherDao {

    static final String SELECT =
            "SELECT t.id, t.user_id, t.full_name, t.position, t.degree, t.email, u.login "
            + "FROM teacher t JOIN app_user u ON u.id = t.user_id ";

    static final String FIND_ALL = SELECT + "ORDER BY t.full_name";
    static final String FIND_BY_ID = SELECT + "WHERE t.id = ?";
    static final String FIND_BY_USER = SELECT + "WHERE t.user_id = ?";
    static final String INSERT_USER =
            "INSERT INTO app_user (login, password_hash, role) VALUES (?, ?, 'TEACHER')";
    static final String INSERT_TEACHER =
            "INSERT INTO teacher (user_id, full_name, position, degree, email) VALUES (?, ?, ?, ?, ?)";
    static final String UPDATE =
            "UPDATE teacher SET full_name = ?, position = ?, degree = ?, email = ? WHERE id = ?";
    static final String DELETE =
            "DELETE FROM app_user WHERE id = (SELECT user_id FROM teacher WHERE id = ?)";

    public JdbcTeacherDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public List<Teacher> findAll() {
        return queryList(FIND_ALL, NO_PARAMS, JdbcTeacherDao::map);
    }

    @Override
    public Optional<Teacher> findById(long id) {
        return queryOne(FIND_BY_ID, ps -> ps.setLong(1, id), JdbcTeacherDao::map);
    }

    @Override
    public Optional<Teacher> findByUserId(long userId) {
        return queryOne(FIND_BY_USER, ps -> ps.setLong(1, userId), JdbcTeacherDao::map);
    }

    @Override
    public long createWithUser(Teacher t, String login, String passwordHash) {
        return inTransaction(c -> {
            long userId = insertReturningId(c, INSERT_USER, ps -> {
                ps.setString(1, login);
                ps.setString(2, passwordHash);
            });
            return insertReturningId(c, INSERT_TEACHER, ps -> {
                ps.setLong(1, userId);
                ps.setString(2, t.getFullName());
                ps.setString(3, t.getPosition());
                setNullableString(ps, 4, t.getDegree());
                setNullableString(ps, 5, t.getEmail());
            });
        });
    }

    @Override
    public void update(Teacher t) {
        executeUpdate(UPDATE, ps -> {
            ps.setString(1, t.getFullName());
            ps.setString(2, t.getPosition());
            setNullableString(ps, 3, t.getDegree());
            setNullableString(ps, 4, t.getEmail());
            ps.setLong(5, t.getId());
        });
    }

    @Override
    public void delete(long id) {
        executeUpdate(DELETE, ps -> ps.setLong(1, id));
    }

    private static Teacher map(ResultSet rs) throws SQLException {
        Teacher t = new Teacher();
        t.setId(rs.getLong("id"));
        t.setUserId(rs.getLong("user_id"));
        t.setFullName(rs.getString("full_name"));
        t.setPosition(rs.getString("position"));
        t.setDegree(rs.getString("degree"));
        t.setEmail(rs.getString("email"));
        t.setLogin(rs.getString("login"));
        return t;
    }
}
