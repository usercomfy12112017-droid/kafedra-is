package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ua.ntu.dept.model.User;

/**
 * Перегляд студентом власної успішності. Ідентифікатор студента береться
 * з сесії, а не з параметрів запиту, тому переглянути чужі оцінки неможливо.
 */
@WebServlet("/student/grades")
public class StudentGradesServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        req.setAttribute("record", services().grades.studentRecord(user.getProfileId()));
        forward(req, resp, "student/grades.jsp");
    }
}
