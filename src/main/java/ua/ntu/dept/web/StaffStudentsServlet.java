package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Пошук, фільтрація та сортування студентів (адміністратор і викладачі).
 * Параметри GET-запиту: q, groupId, sort.
 */
@WebServlet("/staff/students")
public class StaffStudentsServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long groupId = longParam(req, "groupId");
        String q = param(req, "q");
        String sort = param(req, "sort");
        req.setAttribute("students", services().students.search(q, groupId, sort));
        req.setAttribute("groups", services().groups.findAll());
        req.setAttribute("q", q);
        req.setAttribute("groupId", groupId);
        req.setAttribute("sort", sort);
        forward(req, resp, "staff/students.jsp");
    }
}
