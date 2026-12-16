package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Відомість групи з дисципліни (адміністратор і викладачі), сторінка придатна для друку.
 */
@WebServlet("/staff/sheet")
public class SheetServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long groupId = longParam(req, "groupId");
        Long disciplineId = longParam(req, "disciplineId");
        req.setAttribute("groups", services().groups.findAll());
        req.setAttribute("disciplines", services().disciplines.findAll());
        req.setAttribute("groupId", groupId);
        req.setAttribute("disciplineId", disciplineId);
        if (groupId != null && disciplineId != null) {
            req.setAttribute("book", services().grades.sheet(groupId, disciplineId));
        }
        forward(req, resp, "staff/sheet.jsp");
    }
}
