package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ua.ntu.dept.service.BusinessException;

/**
 * Закріплення викладачів за дисциплінами та групами (адміністратор).
 */
@WebServlet("/admin/assignments")
public class AssignmentServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private static final String LIST = "/admin/assignments";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("assignments", services().assignments.findAll());
        req.setAttribute("teachers", services().teachers.findAll());
        req.setAttribute("disciplines", services().disciplines.findAll());
        req.setAttribute("groups", services().groups.findAll());
        forward(req, resp, "admin/assignments.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            if ("delete".equals(param(req, "action"))) {
                services().assignments.delete(requiredId(req, "id"));
                flash(req, "Закріплення видалено");
            } else {
                services().assignments.create(longParam(req, "teacherId"),
                        longParam(req, "disciplineId"), longParam(req, "groupId"));
                flash(req, "Закріплення додано");
            }
        } catch (BusinessException e) {
            flashError(req, e.getMessage());
        }
        redirect(req, resp, LIST);
    }
}
