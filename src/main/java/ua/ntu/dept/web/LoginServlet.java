package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ua.ntu.dept.model.User;
import ua.ntu.dept.service.AuthException;
import ua.ntu.dept.service.ValidationException;
import ua.ntu.dept.util.AccessPolicy;
import ua.ntu.dept.util.CsrfTokens;

/**
 * Форма входу та автентифікація користувача.
 */
@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(LoginServlet.class);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        if (user != null) {
            redirect(req, resp, AccessPolicy.homePath(user.getRole()));
            return;
        }
        forward(req, resp, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String login = param(req, "login");
        String password = req.getParameter("password");
        try {
            User user = services().auth.authenticate(login, password);
            // захист від фіксації сесії: новий ідентифікатор і новий CSRF-токен
            HttpSession session = req.getSession(true);
            req.changeSessionId();
            session.setAttribute(SESSION_USER, user);
            session.setAttribute(CsrfTokens.SESSION_ATTRIBUTE, CsrfTokens.newToken());
            LOG.info("Вхід користувача {} ({})", user.getLogin(), user.getRole());
            redirect(req, resp, AccessPolicy.homePath(user.getRole()));
        } catch (AuthException e) {
            LOG.warn("Невдала спроба входу для логіна {}", login);
            req.setAttribute("login", login);
            req.setAttribute("error", e.getMessage());
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            forward(req, resp, "login.jsp");
        } catch (ValidationException e) {
            req.setAttribute("login", login);
            req.setAttribute("errors", e.getErrors());
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            forward(req, resp, "login.jsp");
        }
    }
}
