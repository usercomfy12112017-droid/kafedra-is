package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ua.ntu.dept.model.ControlType;
import ua.ntu.dept.model.Discipline;
import ua.ntu.dept.service.BusinessException;
import ua.ntu.dept.service.ValidationException;

/**
 * CRUD навчальних дисциплін (адміністратор).
 */
@WebServlet("/admin/disciplines")
public class DisciplineServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private static final String LIST = "/admin/disciplines";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        if ("new".equals(action) || "edit".equals(action)) {
            Discipline d = "new".equals(action) ? new Discipline() : services().disciplines.get(requiredId(req, "id"));
            showForm(req, resp, d);
        } else {
            req.setAttribute("disciplines", services().disciplines.findAll());
            forward(req, resp, "admin/disciplines.jsp");
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, Discipline d)
            throws ServletException, IOException {
        req.setAttribute("discipline", d);
        req.setAttribute("controlTypes", ControlType.values());
        forward(req, resp, "admin/discipline-form.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("delete".equals(param(req, "action"))) {
            try {
                services().disciplines.delete(requiredId(req, "id"));
                flash(req, "Дисципліну видалено");
            } catch (BusinessException e) {
                flashError(req, e.getMessage());
            }
            redirect(req, resp, LIST);
            return;
        }
        Form form = new Form(req);
        Discipline d = new Discipline();
        d.setId(form.id("id"));
        d.setName(form.text("name"));
        d.setCredits(form.integer("credits", "Кредити ECTS"));
        d.setTotalHours(form.integer("totalHours", "Кількість годин"));
        d.setSemester(form.integer("semester", "Семестр"));
        try {
            d.setControlType(ControlType.valueOf(form.text("controlType")));
        } catch (IllegalArgumentException e) {
            d.setControlType(null);
        }
        if (!form.hasErrors()) {
            try {
                services().disciplines.save(d);
            } catch (ValidationException e) {
                form.merge(e);
            }
        }
        if (form.hasErrors()) {
            req.setAttribute("errors", form.getErrors());
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            showForm(req, resp, d);
        } else {
            flash(req, "Дисципліну збережено");
            redirect(req, resp, LIST);
        }
    }
}
