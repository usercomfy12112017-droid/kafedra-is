package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ua.ntu.dept.service.ValidationException;

/**
 * Зміна власного пароля будь-яким авторизованим користувачем.
 */
@WebServlet("/profile/password")
public class PasswordServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        forward(req, resp, "password.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            services().auth.changePassword(currentUser(req), req.getParameter("oldPassword"),
                    req.getParameter("newPassword"), req.getParameter("repeat"));
            flash(req, "Пароль змінено");
            redirect(req, resp, "/home");
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            forward(req, resp, "password.jsp");
        }
    }
}
