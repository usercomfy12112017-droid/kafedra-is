package ua.ntu.dept;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;

import ua.ntu.dept.model.StudentRecord;
import ua.ntu.dept.model.User;
import ua.ntu.dept.web.GroupServlet;
import ua.ntu.dept.web.LoginServlet;
import ua.ntu.dept.web.LogoutServlet;
import ua.ntu.dept.web.StudentGradesServlet;
import ua.ntu.dept.web.TeacherGradesServlet;

/**
 * Перевірка контролерів (сервлетів) разом із сервісами: сценарії входу, виходу,
 * розмежування даних між користувачами та обробки помилок форм.
 */
class WebFlowTest {

    private Sample sample;

    @BeforeEach
    void setUp() {
        sample = new Sample();
    }

    private <T extends HttpServlet> T init(T servlet) throws ServletException {
        servlet.init(Http.config(sample.services));
        return servlet;
    }

    @Test
    @DisplayName("TC-39: успішний вхід перенаправляє на сторінку ролі та кладе користувача в сесію")
    void loginSuccess() throws Exception {
        Http.Request req = Http.post("/login").withCsrf().param("login", "t.kovalenko").param("password", "Teacher2026!");
        init(new LoginServlet()).service(req.proxy, req.response.proxy);
        assertEquals("/dept/teacher/grades", req.response.redirect);
        User u = (User) req.session.attributes.get("user");
        assertNotNull(u);
        assertEquals("t.kovalenko", u.getLogin());
        assertNull(u.getPasswordHash());
    }

    @Test
    @DisplayName("TC-40: вхід адміністратора і студента веде на їхні початкові сторінки")
    void loginRedirectsByRole() throws Exception {
        Http.Request a = Http.post("/login").withCsrf().param("login", "admin").param("password", "Admin2026!");
        init(new LoginServlet()).service(a.proxy, a.response.proxy);
        assertEquals("/dept/admin/students", a.response.redirect);

        Http.Request s = Http.post("/login").withCsrf().param("login", "s.melnyk").param("password", "Student2026!");
        init(new LoginServlet()).service(s.proxy, s.response.proxy);
        assertEquals("/dept/student/grades", s.response.redirect);
    }

    @Test
    @DisplayName("TC-41: неправильний пароль: код 401, повернення на форму з повідомленням, без сесійного користувача")
    void loginFailure() throws Exception {
        Http.Request req = Http.post("/login").withCsrf().param("login", "t.kovalenko").param("password", "bad");
        init(new LoginServlet()).service(req.proxy, req.response.proxy);
        assertEquals(Integer.valueOf(401), req.response.status);
        assertEquals("/WEB-INF/views/login.jsp", req.response.forwardedTo);
        assertEquals("Невірний логін або пароль", req.attributes.get("error"));
        assertNull(req.session.attributes.get("user"));
        assertNull(req.response.redirect);
    }

    @Test
    @DisplayName("TC-42: порожня форма входу: код 400 і помилки полів")
    void loginEmpty() throws Exception {
        Http.Request req = Http.post("/login").withCsrf();
        init(new LoginServlet()).service(req.proxy, req.response.proxy);
        assertEquals(Integer.valueOf(400), req.response.status);
        Map<?, ?> errors = (Map<?, ?>) req.attributes.get("errors");
        assertTrue(errors.containsKey("login") && errors.containsKey("password"));
    }

    @Test
    @DisplayName("TC-43: вихід знищує сесію; після цього захищені сторінки недоступні")
    void logout() throws Exception {
        Http.Request req = Http.post("/logout").loggedIn(sample.sessionUserOf("admin")).withCsrf();
        init(new LogoutServlet()).service(req.proxy, req.response.proxy);
        assertTrue(req.session.invalidated);
        assertEquals("/dept/login", req.response.redirect);
        assertTrue(req.session.attributes.isEmpty());
    }

    @Test
    @DisplayName("TC-44: студент бачить лише власні оцінки; параметр studentId ігнорується")
    void studentSeesOnlyOwnGrades() throws Exception {
        sample.services.grades.saveGrade(sample.t1.getId(), sample.a1.getId(), sample.s1.getId(), "91", null);
        sample.services.grades.saveGrade(sample.t1.getId(), sample.a1.getId(), sample.s2.getId(), "62", null);

        Http.Request req = Http.get("/student/grades").loggedIn(sample.sessionUserOf("s.melnyk"))
                .param("studentId", String.valueOf(sample.s2.getId()));
        init(new StudentGradesServlet()).service(req.proxy, req.response.proxy);

        StudentRecord rec = (StudentRecord) req.attributes.get("record");
        assertEquals(sample.s1.getId(), rec.getStudent().getId());
        assertEquals(1, rec.getRows().size());
        assertEquals(91, rec.getRows().get(0).getScore());
        assertEquals("/WEB-INF/views/student/grades.jsp", req.response.forwardedTo);
    }

    @Test
    @DisplayName("TC-45: викладач через підроблений assignmentId отримує 403")
    void teacherForgedAssignment() throws Exception {
        Http.Request req = Http.post("/teacher/grades").loggedIn(sample.sessionUserOf("t.kovalenko")).withCsrf()
                .param("assignmentId", String.valueOf(sample.a2.getId()))
                .param("studentId", String.valueOf(sample.s3.getId()))
                .param("score", "100");
        init(new TeacherGradesServlet()).service(req.proxy, req.response.proxy);
        assertEquals(Integer.valueOf(403), req.response.error);
        assertTrue(sample.db.grades.isEmpty());
    }

    @Test
    @DisplayName("TC-46: викладач виставляє оцінку через форму; помилкове значення повертає повідомлення, а не 500")
    void teacherGradeForm() throws Exception {
        User teacher = sample.sessionUserOf("t.kovalenko");
        Http.Request ok = Http.post("/teacher/grades").loggedIn(teacher).withCsrf()
                .param("assignmentId", String.valueOf(sample.a1.getId()))
                .param("studentId", String.valueOf(sample.s1.getId()))
                .param("score", "88").param("note", "добре");
        init(new TeacherGradesServlet()).service(ok.proxy, ok.response.proxy);
        assertEquals("/dept/teacher/grades?assignmentId=" + sample.a1.getId(), ok.response.redirect);
        assertEquals("Оцінку збережено", ok.session.attributes.get("flash"));

        Http.Request bad = Http.post("/teacher/grades").loggedIn(teacher).withCsrf()
                .param("assignmentId", String.valueOf(sample.a1.getId()))
                .param("studentId", String.valueOf(sample.s1.getId()))
                .param("score", "150");
        init(new TeacherGradesServlet()).service(bad.proxy, bad.response.proxy);
        assertNull(bad.response.error);
        assertNotNull(bad.session.attributes.get("flashError"));
        assertEquals(88, sample.db.grades.get(0).getScore());
    }

    @Test
    @DisplayName("TC-47: форма групи з некоректним курсом: код 400, форма з помилками, групу не збережено")
    void groupFormInvalid() throws Exception {
        Http.Request req = Http.post("/admin/groups").loggedIn(sample.sessionUserOf("admin")).withCsrf()
                .param("action", "save").param("name", "КН-99м").param("course", "abc").param("specialty", "F3");
        init(new GroupServlet()).service(req.proxy, req.response.proxy);
        assertEquals(Integer.valueOf(400), req.response.status);
        assertEquals("/WEB-INF/views/admin/group-form.jsp", req.response.forwardedTo);
        assertTrue(((Map<?, ?>) req.attributes.get("errors")).containsKey("course"));
        assertEquals(2, sample.db.groups.size());
    }

    @Test
    @DisplayName("TC-48: форма групи: успішне створення та перенаправлення на список")
    void groupFormValid() throws Exception {
        Http.Request req = Http.post("/admin/groups").loggedIn(sample.sessionUserOf("admin")).withCsrf()
                .param("action", "save").param("name", "КН-99м").param("course", "2").param("specialty", "F3");
        init(new GroupServlet()).service(req.proxy, req.response.proxy);
        assertEquals("/dept/admin/groups", req.response.redirect);
        assertEquals(3, sample.db.groups.size());
    }

    @Test
    @DisplayName("TC-49: запис, якого не існує, дає 404")
    void notFound() throws Exception {
        Http.Request req = Http.get("/admin/groups").loggedIn(sample.sessionUserOf("admin"))
                .param("action", "edit").param("id", "424242");
        init(new GroupServlet()).service(req.proxy, req.response.proxy);
        assertEquals(Integer.valueOf(404), req.response.error);

        Http.Request noId = Http.get("/admin/groups").loggedIn(sample.sessionUserOf("admin")).param("action", "edit");
        init(new GroupServlet()).service(noId.proxy, noId.response.proxy);
        assertEquals(Integer.valueOf(404), noId.response.error);
    }
}
