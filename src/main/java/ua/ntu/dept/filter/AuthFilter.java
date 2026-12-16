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

import ua.ntu.dept.util.AccessPolicy;

/**
 * Автентифікація: усі адреси, крім публічних (/login, /css/*, /js/*), доступні
 * лише користувачам, які увійшли в систему. Інакше — перенаправлення на форму входу.
 */
public class AuthFilter implements Filter {

    public static final String SESSION_USER = "user";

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
        if (session == null || session.getAttribute(SESSION_USER) == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        chain.doFilter(req, res);
    }
}
