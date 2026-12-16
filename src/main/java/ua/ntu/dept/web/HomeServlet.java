package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ua.ntu.dept.model.User;
import ua.ntu.dept.util.AccessPolicy;

/**
 * Початкова сторінка: перенаправляє користувача на розділ, що відповідає його ролі.
 */
@WebServlet("/home")
public class HomeServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        redirect(req, resp, AccessPolicy.homePath(user.getRole()));
    }
}
