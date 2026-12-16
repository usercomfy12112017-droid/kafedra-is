package ua.ntu.dept.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import ua.ntu.dept.dao.DaoException;

/**
 * Базовий клас JDBC-реалізацій DAO. Інкапсулює отримання з’єднання з пулу,
 * підготовлені запити (PreparedStatement) і гарантоване закриття ресурсів
 * (try-with-resources). Усі значення передаються лише через параметри «?».
 */
abstract class JdbcSupport {

    /** Заповнення параметрів підготовленого запиту. */
    @FunctionalInterface
    interface Binder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    /** Перетворення рядка результату на об’єкт. */
    @FunctionalInterface
    interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    /** Дія в межах однієї транзакції. */
    @FunctionalInterface
    interface TxWork<T> {
        T run(Connection connection) throws SQLException;
    }

    protected static final Binder NO_PARAMS = ps -> { };

    protected final DataSource dataSource;

    protected JdbcSupport(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    protected <T> List<T> queryList(String sql, Binder binder, RowMapper<T> mapper) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(mapper.map(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new DaoException("Помилка виконання запиту", e);
        }
    }

    protected <T> Optional<T> queryOne(String sql, Binder binder, RowMapper<T> mapper) {
        List<T> list = queryList(sql, binder, mapper);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    protected int executeUpdate(String sql, Binder binder) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Помилка виконання оновлення", e);
        }
    }

    protected long insertReturningId(String sql, Binder binder) {
        try (Connection c = dataSource.getConnection()) {
            return insertReturningId(c, sql, binder);
        } catch (SQLException e) {
            throw new DaoException("Помилка додавання запису", e);
        }
    }

    protected static long insertReturningId(Connection c, String sql, Binder binder) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, new String[] {"id"})) {
            binder.bind(ps);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new SQLException("Ідентифікатор нового запису не повернуто");
            }
        }
    }

    /** Виконує дію в транзакції: commit у разі успіху, rollback у разі помилки. */
    protected <T> T inTransaction(TxWork<T> work) {
        try (Connection c = dataSource.getConnection()) {
            boolean oldAutoCommit = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(oldAutoCommit);
            }
        } catch (SQLException e) {
            throw new DaoException("Помилка виконання транзакції", e);
        }
    }

    protected static Long getLong(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }

    protected static void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(index, java.sql.Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }
}
