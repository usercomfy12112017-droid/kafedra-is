package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ua.ntu.dept.model.Teacher;
import ua.ntu.dept.service.BusinessException;
import ua.ntu.dept.service.ValidationException;

/**
 * CRUD викладачів (адміністратор).
 */
@WebServlet("/admin/teachers")
public class TeacherAdminServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private static final String LIST = "/admin/teachers";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        if ("new".equals(action)) {
            showForm(req, resp, new Teacher(), "");
        } else if ("edit".equals(action)) {
            Teacher t = services().teachers.get(requiredId(req, "id"));
            showForm(req, resp, t, t.getLogin());
        } else {
            req.setAttribute("teachers", services().teachers.findAll());
            forward(req, resp, "admin/teachers.jsp");
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, Teacher t, String login)
            throws ServletException, IOException {
        req.setAttribute("teacher", t);
        req.setAttribute("login", login);
        forward(req, resp, "admin/teacher-form.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("delete".equals(param(req, "action"))) {
            try {
                services().teachers.delete(requiredId(req, "id"));
                flash(req, "Викладача видалено");
            } catch (BusinessException e) {
                flashError(req, e.getMessage());
            }
            redirect(req, resp, LIST);
            return;
        }
        Form form = new Form(req);
        Teacher t = new Teacher();
        t.setId(form.id("id"));
        t.setFullName(form.text("fullName"));
        t.setPosition(form.text("position"));
        t.setDegree(form.optional("degree"));
        t.setEmail(form.optional("email"));
        String login = form.text("login");
        try {
            if (t.getId() == null) {
                services().teachers.create(t, login, req.getParameter("password"));
            } else {
                services().teachers.update(t);
            }
        } catch (ValidationException e) {
            form.merge(e);
        }
        if (form.hasErrors()) {
            req.setAttribute("errors", form.getErrors());
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            showForm(req, resp, t, login);
        } else {
            flash(req, "Викладача збережено");
            redirect(req, resp, LIST);
        }
    }
}
