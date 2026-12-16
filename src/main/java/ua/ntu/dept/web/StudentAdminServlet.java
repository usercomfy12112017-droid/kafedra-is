package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ua.ntu.dept.model.Student;
import ua.ntu.dept.service.BusinessException;
import ua.ntu.dept.service.ValidationException;

/**
 * CRUD студентів (адміністратор): створення облікового запису разом із карткою студента.
 */
@WebServlet("/admin/students")
public class StudentAdminServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private static final String LIST = "/admin/students";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        if ("new".equals(action)) {
            showForm(req, resp, new Student(), "");
        } else if ("edit".equals(action)) {
            Student s = services().students.get(requiredId(req, "id"));
            showForm(req, resp, s, s.getLogin());
        } else {
            Long groupId = longParam(req, "groupId");
            req.setAttribute("students", services().students.search(
                    param(req, "q"), groupId, param(req, "sort")));
            req.setAttribute("groups", services().groups.findAll());
            req.setAttribute("q", param(req, "q"));
            req.setAttribute("groupId", groupId);
            req.setAttribute("sort", param(req, "sort"));
            forward(req, resp, "admin/students.jsp");
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, Student s, String login)
            throws ServletException, IOException {
        req.setAttribute("student", s);
        req.setAttribute("login", login);
        req.setAttribute("groups", services().groups.findAll());
        forward(req, resp, "admin/student-form.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("delete".equals(param(req, "action"))) {
            try {
                services().students.delete(requiredId(req, "id"));
                flash(req, "Студента видалено");
            } catch (BusinessException e) {
                flashError(req, e.getMessage());
            }
            redirect(req, resp, LIST);
            return;
        }
        Form form = new Form(req);
        Student s = new Student();
        s.setId(form.id("id"));
        s.setGroupId(form.id("groupId"));
        s.setFullName(form.text("fullName"));
        s.setRecordBookNo(form.text("recordBookNo"));
        s.setEmail(form.optional("email"));
        String login = form.text("login");
        try {
            if (s.getId() == null) {
                services().students.create(s, login, req.getParameter("password"));
            } else {
                services().students.update(s);
            }
        } catch (ValidationException e) {
            form.merge(e);
        }
        if (form.hasErrors()) {
            req.setAttribute("errors", form.getErrors());
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            showForm(req, resp, s, login);
        } else {
            flash(req, "Студента збережено");
            redirect(req, resp, LIST);
        }
    }
}
