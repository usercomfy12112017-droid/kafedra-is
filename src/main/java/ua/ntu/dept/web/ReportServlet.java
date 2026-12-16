package ua.ntu.dept.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Звіт про успішність за групами та дисциплінами (адміністратор і викладачі).
 */
@WebServlet("/staff/report")
public class ReportServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("stats", services().grades.statistics());
        forward(req, resp, "staff/report.jsp");
    }
}
