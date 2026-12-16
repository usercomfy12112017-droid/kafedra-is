package ua.ntu.dept.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ua.ntu.dept.model.User;
import ua.ntu.dept.util.AccessPolicy;

/**
 * Авторизація: перевіряє, чи дозволено ролі поточного користувача
 * звертатися до запитаної адреси (див. {@link AccessPolicy}). Перевірка
 * виконується на сервері для кожного запиту, а не лише приховуванням посилань.
 */
public class RoleFilter implements Filter {

    private static final Logger LOG = LoggerFactory.getLogger(RoleFilter.class);

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getServletPath();
        if (AccessPolicy.isPublic(path)) {
            chain.doFilter(req, res);
            return;
        }
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(AuthFilter.SESSION_USER);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (!AccessPolicy.isAllowed(path, user.getRole())) {
            LOG.warn("Користувачу {} ({}) заборонено доступ до {}", user.getLogin(), user.getRole(), path);
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(req, res);
    }
}
