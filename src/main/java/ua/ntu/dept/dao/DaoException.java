package ua.ntu.dept.dao;

import java.sql.SQLException;

/**
 * Помилка шару доступу до даних. Обгортає {@link SQLException} і дає змогу
 * сервісам розпізнати порушення обмежень БД за кодом SQLSTATE.
 */
public class DaoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** SQLSTATE порушення унікальності (PostgreSQL, MySQL). */
    public static final String UNIQUE_VIOLATION = "23505";
    /** SQLSTATE порушення зовнішнього ключа. */
    public static final String FOREIGN_KEY_VIOLATION = "23503";

    private final String sqlState;

    public DaoException(String message, SQLException cause) {
        super(message, cause);
        this.sqlState = cause == null ? null : cause.getSQLState();
    }

    public DaoException(String message) {
        super(message);
        this.sqlState = null;
    }

    public String getSqlState() {
        return sqlState;
    }

    public boolean isUniqueViolation() {
        return UNIQUE_VIOLATION.equals(sqlState);
    }

    public boolean isForeignKeyViolation() {
        return FOREIGN_KEY_VIOLATION.equals(sqlState);
    }
}
