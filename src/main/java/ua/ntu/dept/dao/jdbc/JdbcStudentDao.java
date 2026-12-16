package ua.ntu.dept.dao.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import javax.sql.DataSource;

import ua.ntu.dept.dao.StudentDao;
import ua.ntu.dept.model.Student;

/**
 * JDBC-реалізація {@link StudentDao}.
 * <p>
 * Динамічні частини запиту (умови пошуку, порядок сортування) складаються лише з
 * фіксованих фрагментів коду; значення користувача завжди передаються через «?».
 */
public class JdbcStudentDao extends JdbcSupport implements StudentDao {

    static final String SELECT =
            "SELECT s.id, s.user_id, s.group_id, g.name AS group_name, s.full_name, "
            + "s.record_book_no, s.email, u.login "
            + "FROM student s "
            + "JOIN student_group g ON g.id = s.group_id "
            + "JOIN app_user u ON u.id = s.user_id ";

    static final String FIND_BY_GROUP = SELECT + "WHERE s.group_id = ? ORDER BY s.full_name";
    static final String FIND_BY_ID = SELECT + "WHERE s.id = ?";
    static final String FIND_BY_USER = SELECT + "WHERE s.user_id = ?";

    static final String INSERT_USER =
            "INSERT INTO app_user (login, password_hash, role) VALUES (?, ?, 'STUDENT')";
    static final String INSERT_STUDENT =
            "INSERT INTO student (user_id, group_id, full_name, record_book_no, email) VALUES (?, ?, ?, ?, ?)";
    static final String UPDATE =
            "UPDATE student SET group_id = ?, full_name = ?, record_book_no = ?, email = ? WHERE id = ?";
    static final String DELETE =
            "DELETE FROM app_user WHERE id = (SELECT user_id FROM student WHERE id = ?)";

    static final String SEARCH_CONDITION =
            " AND (LOWER(s.full_name) LIKE ? ESCAPE '\\' OR LOWER(s.record_book_no) LIKE ? ESCAPE '\\')";

    public JdbcStudentDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public List<Student> search(String query, Long groupId, String sort) {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1 = 1");
        String pattern = null;
        if (query != null && !query.isBlank()) {
            sql.append(SEARCH_CONDITION);
            pattern = "%" + escapeLike(query.trim().toLowerCase(Locale.ROOT)) + "%";
        }
        if (groupId != null) {
            sql.append(" AND s.group_id = ?");
        }
        sql.append(" ORDER BY ").append(orderBy(sort));
        final String likePattern = pattern;
        return queryList(sql.toString(), ps -> {
            int i = 1;
            if (likePattern != null) {
                ps.setString(i++, likePattern);
                ps.setString(i++, likePattern);
            }
            if (groupId != null) {
                ps.setLong(i, groupId);
            }
        }, JdbcStudentDao::map);
    }

    /** Відображення ключа сортування на фіксований фрагмент SQL (білий список). */
    static String orderBy(String sort) {
        if ("group".equals(sort)) {
            return "g.name, s.full_name";
        } else if ("book".equals(sort)) {
            return "s.record_book_no";
        }
        return "s.full_name";
    }

    /** Екранування службових символів оператора LIKE. */
    static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    @Override
    public List<Student> findByGroup(long groupId) {
        return queryList(FIND_BY_GROUP, ps -> ps.setLong(1, groupId), JdbcStudentDao::map);
    }

    @Override
    public Optional<Student> findById(long id) {
        return queryOne(FIND_BY_ID, ps -> ps.setLong(1, id), JdbcStudentDao::map);
    }

    @Override
    public Optional<Student> findByUserId(long userId) {
        return queryOne(FIND_BY_USER, ps -> ps.setLong(1, userId), JdbcStudentDao::map);
    }

    @Override
    public long createWithUser(Student s, String login, String passwordHash) {
        return inTransaction(c -> {
            long userId = insertReturningId(c, INSERT_USER, ps -> {
                ps.setString(1, login);
                ps.setString(2, passwordHash);
            });
            return insertReturningId(c, INSERT_STUDENT, ps -> {
                ps.setLong(1, userId);
                ps.setLong(2, s.getGroupId());
                ps.setString(3, s.getFullName());
                ps.setString(4, s.getRecordBookNo());
                setNullableString(ps, 5, s.getEmail());
            });
        });
    }

    @Override
    public void update(Student s) {
        executeUpdate(UPDATE, ps -> {
            ps.setLong(1, s.getGroupId());
            ps.setString(2, s.getFullName());
            ps.setString(3, s.getRecordBookNo());
            setNullableString(ps, 4, s.getEmail());
            ps.setLong(5, s.getId());
        });
    }

    @Override
    public void delete(long id) {
        executeUpdate(DELETE, ps -> ps.setLong(1, id));
    }

    private static Student map(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getLong("id"));
        s.setUserId(rs.getLong("user_id"));
        s.setGroupId(rs.getLong("group_id"));
        s.setGroupName(rs.getString("group_name"));
        s.setFullName(rs.getString("full_name"));
        s.setRecordBookNo(rs.getString("record_book_no"));
        s.setEmail(rs.getString("email"));
        s.setLogin(rs.getString("login"));
        return s;
    }
}
