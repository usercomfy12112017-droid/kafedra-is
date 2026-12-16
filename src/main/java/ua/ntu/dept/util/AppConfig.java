package ua.ntu.dept.util;

/**
 * Параметри підключення до БД. Значення беруться зі змінних середовища
 * (або системних властивостей JVM з тими самими назвами) і не зберігаються
 * у репозиторії.
 */
public final class AppConfig {

    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;
    private final int poolSize;

    public AppConfig(String dbUrl, String dbUser, String dbPassword, int poolSize) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
        this.poolSize = poolSize;
    }

    public static AppConfig fromEnvironment() {
        return new AppConfig(
                read("DEPT_DB_URL", "jdbc:postgresql://localhost:5432/dept_is"),
                read("DEPT_DB_USER", "dept_user"),
                read("DEPT_DB_PASSWORD", ""),
                Integer.parseInt(read("DEPT_DB_POOL", "10")));
    }

    private static String read(String name, String defaultValue) {
        String value = System.getProperty(name);
        if (value == null || value.isBlank()) {
            value = System.getenv(name);
        }
        return value == null || value.isBlank() ? defaultValue : value;
    }

    public String getDbUrl() {
        return dbUrl;
    }

    public String getDbUser() {
        return dbUser;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public int getPoolSize() {
        return poolSize;
    }
}
