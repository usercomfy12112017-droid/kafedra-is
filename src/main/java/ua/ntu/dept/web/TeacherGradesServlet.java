package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ua.ntu.dept.model.User;
import ua.ntu.dept.service.BusinessException;

/**
 * Робота викладача: список власних дисциплін і виставлення оцінок.
 * Без параметра assignmentId показується перелік закріплень, з ним — журнал групи.
 */
@WebServlet("/teacher/grades")
public class TeacherGradesServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User teacher = currentUser(req);
        Long assignmentId = longParam(req, "assignmentId");
        if (assignmentId == null) {
            req.setAttribute("assignments", services().grades.assignmentsOf(teacher.getProfileId()));
            forward(req, resp, "teacher/subjects.jsp");
        } else {
            req.setAttribute("book", services().grades.gradebook(teacher.getProfileId(), assignmentId));
            forward(req, resp, "teacher/grades.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User teacher = currentUser(req);
        long assignmentId = requiredId(req, "assignmentId");
        long studentId = requiredId(req, "studentId");
        try {
            if ("delete".equals(param(req, "action"))) {
                services().grades.deleteGrade(teacher.getProfileId(), assignmentId, studentId);
                flash(req, "Оцінку видалено");
            } else {
                services().grades.saveGrade(teacher.getProfileId(), assignmentId, studentId,
                        req.getParameter("score"), req.getParameter("note"));
                flash(req, "Оцінку збережено");
            }
        } catch (BusinessException e) {
            flashError(req, e.getMessage());
        }
        redirect(req, resp, "/teacher/grades?assignmentId=" + assignmentId);
    }
}
