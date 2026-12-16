package ua.ntu.dept.web;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ua.ntu.dept.service.Services;
import ua.ntu.dept.util.AppConfig;

/**
 * Ініціалізація застосунку: створює пул з’єднань HikariCP і сервіси та
 * зберігає їх у {@link ServletContext}; при зупинці закриває пул.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger LOG = LoggerFactory.getLogger(AppContextListener.class);
    private static final String DATASOURCE_KEY = "dataSource";

    @Override
    public void contextInitialized(ServletContextEvent event) {
        AppConfig cfg = AppConfig.fromEnvironment();
        HikariConfig hc = new HikariConfig();
        // Tomcat ініціалізує DriverManager до завантаження застосунку, тому драйвер
        // із WEB-INF/lib сам не реєструється («No suitable driver»): вказуємо його явно
        hc.setDriverClassName("org.postgresql.Driver");
        hc.setJdbcUrl(cfg.getDbUrl());
        hc.setUsername(cfg.getDbUser());
        hc.setPassword(cfg.getDbPassword());
        hc.setMaximumPoolSize(cfg.getPoolSize());
        hc.setPoolName("dept-pool");
        HikariDataSource ds = new HikariDataSource(hc);
        ServletContext ctx = event.getServletContext();
        ctx.setAttribute(DATASOURCE_KEY, ds);
        ctx.setAttribute(Services.KEY, Services.create(ds));
        LOG.info("Застосунок запущено, БД: {}", cfg.getDbUrl());
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        Object ds = event.getServletContext().getAttribute(DATASOURCE_KEY);
        if (ds instanceof HikariDataSource) {
            ((HikariDataSource) ds).close();
            LOG.info("Пул з’єднань закрито");
        }
    }
}
