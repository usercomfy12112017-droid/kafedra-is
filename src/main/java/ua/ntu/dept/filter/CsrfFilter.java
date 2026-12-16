package ua.ntu.dept.filter;

import java.io.IOException;
import java.util.Set;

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

import ua.ntu.dept.util.CsrfTokens;

/**
 * Захист від CSRF: для кожної сесії створюється випадковий токен, який
 * обов’язково повертається у прихованому полі {@code _csrf} усіх небезпечних
 * (не GET/HEAD/OPTIONS) запитів.
 */
public class CsrfFilter implements Filter {

    private static final Logger LOG = LoggerFactory.getLogger(CsrfFilter.class);
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getServletPath();
        if (path.startsWith("/css/") || path.startsWith("/js/")) {
            chain.doFilter(req, res);
            return;
        }
        HttpSession session = request.getSession(true);
        String token = (String) session.getAttribute(CsrfTokens.SESSION_ATTRIBUTE);
        if (token == null) {
            token = CsrfTokens.newToken();
            session.setAttribute(CsrfTokens.SESSION_ATTRIBUTE, token);
        }
        if (!SAFE_METHODS.contains(request.getMethod())) {
            String actual = request.getParameter(CsrfTokens.PARAMETER);
            if (!CsrfTokens.matches(token, actual)) {
                LOG.warn("Відхилено запит {} {} без чинного CSRF-токена", request.getMethod(), path);
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Недійсний CSRF-токен");
                return;
            }
        }
        chain.doFilter(req, res);
    }
}
