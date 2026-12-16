package ua.ntu.dept.dao.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import javax.sql.DataSource;

import ua.ntu.dept.dao.UserDao;
import ua.ntu.dept.model.Role;
import ua.ntu.dept.model.User;

/**
 * JDBC-реалізація {@link UserDao}.
 */
public class JdbcUserDao extends JdbcSupport implements UserDao {

    static final String SELECT_USER =
            "SELECT u.id, u.login, u.password_hash, u.role, u.enabled, "
            + "COALESCE(t.id, s.id) AS profile_id, "
            + "COALESCE(t.full_name, s.full_name, u.login) AS display_name "
            + "FROM app_user u "
            + "LEFT JOIN teacher t ON t.user_id = u.id "
            + "LEFT JOIN student s ON s.user_id = u.id ";

    static final String BY_LOGIN = SELECT_USER + "WHERE u.login = ?";
    static final String BY_ID = SELECT_USER + "WHERE u.id = ?";
    static final String UPDATE_PASSWORD = "UPDATE app_user SET password_hash = ? WHERE id = ?";
    static final String COUNT = "SELECT COUNT(*) FROM app_user";

    public JdbcUserDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return queryOne(BY_LOGIN, ps -> ps.setString(1, login), JdbcUserDao::map);
    }

    @Override
    public Optional<User> findById(long id) {
        return queryOne(BY_ID, ps -> ps.setLong(1, id), JdbcUserDao::map);
    }

    @Override
    public void updatePassword(long userId, String passwordHash) {
        executeUpdate(UPDATE_PASSWORD, ps -> {
            ps.setString(1, passwordHash);
            ps.setLong(2, userId);
        });
    }

    @Override
    public long count() {
        return queryOne(COUNT, NO_PARAMS, rs -> rs.getLong(1)).orElse(0L);
    }

    private static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setLogin(rs.getString("login"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(Role.valueOf(rs.getString("role")));
        u.setEnabled(rs.getBoolean("enabled"));
        u.setProfileId(getLong(rs, "profile_id"));
        u.setDisplayName(rs.getString("display_name"));
        return u;
    }
}
