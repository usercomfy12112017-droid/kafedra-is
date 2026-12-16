package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ua.ntu.dept.model.StudentGroup;
import ua.ntu.dept.service.BusinessException;
import ua.ntu.dept.service.ValidationException;

/**
 * CRUD навчальних груп (адміністратор).
 * GET: список, ?action=new, ?action=edit&amp;id=; POST: action=save | delete.
 */
@WebServlet("/admin/groups")
public class GroupServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private static final String LIST = "/admin/groups";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        if ("new".equals(action)) {
            req.setAttribute("group", new StudentGroup());
            forward(req, resp, "admin/group-form.jsp");
        } else if ("edit".equals(action)) {
            req.setAttribute("group", services().groups.get(requiredId(req, "id")));
            forward(req, resp, "admin/group-form.jsp");
        } else {
            req.setAttribute("groups", services().groups.findAll());
            forward(req, resp, "admin/groups.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        if ("delete".equals(action)) {
            try {
                services().groups.delete(requiredId(req, "id"));
                flash(req, "Групу видалено");
            } catch (BusinessException e) {
                flashError(req, e.getMessage());
            }
            redirect(req, resp, LIST);
            return;
        }
        Form form = new Form(req);
        StudentGroup g = new StudentGroup();
        g.setId(form.id("id"));
        g.setName(form.text("name"));
        g.setCourse(form.integer("course", "Курс"));
        g.setSpecialty(form.text("specialty"));
        if (!form.hasErrors()) {
            try {
                services().groups.save(g);
            } catch (ValidationException e) {
                form.merge(e);
            }
        }
        if (form.hasErrors()) {
            req.setAttribute("group", g);
            req.setAttribute("errors", form.getErrors());
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            forward(req, resp, "admin/group-form.jsp");
        } else {
            flash(req, "Групу збережено");
            redirect(req, resp, LIST);
        }
    }
}
