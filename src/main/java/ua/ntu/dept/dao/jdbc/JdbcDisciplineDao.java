package ua.ntu.dept.dao.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import ua.ntu.dept.dao.DisciplineDao;
import ua.ntu.dept.model.ControlType;
import ua.ntu.dept.model.Discipline;

/**
 * JDBC-реалізація {@link DisciplineDao}.
 */
public class JdbcDisciplineDao extends JdbcSupport implements DisciplineDao {

    static final String COLUMNS = "SELECT id, name, credits, total_hours, control_type, semester FROM discipline ";
    static final String FIND_ALL = COLUMNS + "ORDER BY semester, name";
    static final String FIND_BY_ID = COLUMNS + "WHERE id = ?";
    static final String INSERT =
            "INSERT INTO discipline (name, credits, total_hours, control_type, semester) VALUES (?, ?, ?, ?, ?)";
    static final String UPDATE =
            "UPDATE discipline SET name = ?, credits = ?, total_hours = ?, control_type = ?, semester = ? WHERE id = ?";
    static final String DELETE = "DELETE FROM discipline WHERE id = ?";

    public JdbcDisciplineDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public List<Discipline> findAll() {
        return queryList(FIND_ALL, NO_PARAMS, JdbcDisciplineDao::map);
    }

    @Override
    public Optional<Discipline> findById(long id) {
        return queryOne(FIND_BY_ID, ps -> ps.setLong(1, id), JdbcDisciplineDao::map);
    }

    @Override
    public long create(Discipline d) {
        return insertReturningId(INSERT, ps -> {
            ps.setString(1, d.getName());
            ps.setInt(2, d.getCredits());
            ps.setInt(3, d.getTotalHours());
            ps.setString(4, d.getControlType().name());
            ps.setInt(5, d.getSemester());
        });
    }

    @Override
    public void update(Discipline d) {
        executeUpdate(UPDATE, ps -> {
            ps.setString(1, d.getName());
            ps.setInt(2, d.getCredits());
            ps.setInt(3, d.getTotalHours());
            ps.setString(4, d.getControlType().name());
            ps.setInt(5, d.getSemester());
            ps.setLong(6, d.getId());
        });
    }

    @Override
    public void delete(long id) {
        executeUpdate(DELETE, ps -> ps.setLong(1, id));
    }

    private static Discipline map(ResultSet rs) throws SQLException {
        Discipline d = new Discipline();
        d.setId(rs.getLong("id"));
        d.setName(rs.getString("name"));
        d.setCredits(rs.getInt("credits"));
        d.setTotalHours(rs.getInt("total_hours"));
        d.setControlType(ControlType.valueOf(rs.getString("control_type")));
        d.setSemester(rs.getInt("semester"));
        return d;
    }
}
