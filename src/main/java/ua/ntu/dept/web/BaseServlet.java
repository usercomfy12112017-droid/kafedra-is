package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ua.ntu.dept.dao.DaoException;
import ua.ntu.dept.model.User;
import ua.ntu.dept.service.ForbiddenException;
import ua.ntu.dept.service.NotFoundException;
import ua.ntu.dept.service.Services;

/**
 * Базовий клас контролерів: доступ до сервісів, поточного користувача,
 * повідомлень (flash), перенаправлень і централізована обробка помилок.
 */
public abstract class BaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(BaseServlet.class);

    public static final String VIEWS = "/WEB-INF/views/";
    public static final String SESSION_USER = "user";
    private static final String FLASH = "flash";
    private static final String FLASH_ERROR = "flashError";

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            super.service(req, resp);
        } catch (NotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (ForbiddenException e) {
            LOG.warn("Заборонений доступ: {}", e.getMessage());
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
        } catch (DaoException e) {
            LOG.error("Помилка бази даних", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Помилка бази даних");
        }
    }

    protected Services services() {
        return (Services) getServletContext().getAttribute(Services.KEY);
    }

    protected User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute(SESSION_USER);
    }

    /** Показує JSP-сторінку з каталогу WEB-INF/views. */
    protected void forward(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        moveFlashToRequest(req);
        req.getRequestDispatcher(VIEWS + view).forward(req, resp);
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    protected void flash(HttpServletRequest req, String message) {
        req.getSession().setAttribute(FLASH, message);
    }

    protected void flashError(HttpServletRequest req, String message) {
        req.getSession().setAttribute(FLASH_ERROR, message);
    }

    private void moveFlashToRequest(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        Object ok = session.getAttribute(FLASH);
        Object err = session.getAttribute(FLASH_ERROR);
        if (ok != null) {
            req.setAttribute(FLASH, ok);
            session.removeAttribute(FLASH);
        }
        if (err != null) {
            req.setAttribute(FLASH_ERROR, err);
            session.removeAttribute(FLASH_ERROR);
        }
    }

    /** Значення параметра без пробілів по краях; ніколи не повертає null. */
    protected static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    /** Числовий параметр або null, якщо його немає чи він некоректний. */
    protected static Long longParam(HttpServletRequest req, String name) {
        String v = param(req, name);
        if (v.isEmpty() || v.length() > 18) {
            return null;
        }
        try {
            return Long.valueOf(v);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Обов’язковий числовий параметр: якщо його немає, повертається 404. */
    protected static long requiredId(HttpServletRequest req, String name) {
        Long id = longParam(req, name);
        if (id == null) {
            throw new NotFoundException("Не вказано ідентифікатор");
        }
        return id;
    }
}
