package ua.ntu.dept;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import jakarta.servlet.ServletException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ua.ntu.dept.filter.AuthFilter;
import ua.ntu.dept.filter.CsrfFilter;
import ua.ntu.dept.filter.EncodingFilter;
import ua.ntu.dept.filter.RoleFilter;
import ua.ntu.dept.model.User;
import ua.ntu.dept.util.AccessPolicy;

class SecurityFiltersTest {

    private Sample sample;
    private User admin;
    private User teacher;
    private User student;

    @BeforeEach
    void setUp() {
        sample = new Sample();
        admin = sample.sessionUserOf("admin");
        teacher = sample.sessionUserOf("t.kovalenko");
        student = sample.sessionUserOf("s.melnyk");
    }

    private Http.Chain runAuth(Http.Request req) throws IOException, ServletException {
        Http.Chain chain = new Http.Chain();
        new AuthFilter().doFilter(req.proxy, req.response.proxy, chain.proxy);
        return chain;
    }

    private Http.Chain runRole(Http.Request req) throws IOException, ServletException {
        Http.Chain chain = new Http.Chain();
        new RoleFilter().doFilter(req.proxy, req.response.proxy, chain.proxy);
        return chain;
    }

    @Test
    @DisplayName("TC-09: гість без входу перенаправляється на /login")
    void guestRedirectedToLogin() throws Exception {
        Http.Request req = Http.get("/admin/students");
        Http.Chain chain = runAuth(req);
        assertFalse(chain.called);
        assertEquals("/dept/login", req.response.redirect);
    }

    @Test
    @DisplayName("TC-10: сторінка входу та CSS доступні без автентифікації")
    void publicPaths() throws Exception {
        assertTrue(runAuth(Http.get("/login")).called);
        assertTrue(runAuth(Http.get("/css/style.css")).called);
    }

    @Test
    @DisplayName("TC-11: студент не має доступу до розділу адміністратора (403)")
    void studentCannotOpenAdmin() throws Exception {
        Http.Request req = Http.get("/admin/students").loggedIn(student);
        Http.Chain chain = runRole(req);
        assertFalse(chain.called);
        assertEquals(Integer.valueOf(403), req.response.error);
    }

    @Test
    @DisplayName("TC-12: студент не має доступу до виставлення оцінок (403)")
    void studentCannotOpenTeacherArea() throws Exception {
        Http.Request req = Http.post("/teacher/grades").loggedIn(student);
        runRole(req);
        assertEquals(Integer.valueOf(403), req.response.error);
    }

    @Test
    @DisplayName("TC-13: викладач не має доступу до керування групами, але має до відомості")
    void teacherAccess() throws Exception {
        Http.Request denied = Http.get("/admin/groups").loggedIn(teacher);
        assertFalse(runRole(denied).called);
        assertEquals(Integer.valueOf(403), denied.response.error);

        Http.Request allowed = Http.get("/staff/sheet").loggedIn(teacher);
        assertTrue(runRole(allowed).called);
        assertNull(allowed.response.error);
    }

    @Test
    @DisplayName("TC-14: адміністратор має доступ до розділу керування, але не до журналу викладача")
    void adminAccess() throws Exception {
        assertTrue(runRole(Http.get("/admin/students").loggedIn(admin)).called);
        assertTrue(runRole(Http.get("/staff/report").loggedIn(admin)).called);
        Http.Request req = Http.get("/teacher/grades").loggedIn(admin);
        assertFalse(runRole(req).called);
        assertEquals(Integer.valueOf(403), req.response.error);
    }

    @Test
    @DisplayName("TC-15: POST без CSRF-токена відхиляється (403), з токеном — проходить")
    void csrfProtection() throws Exception {
        Http.Request bad = Http.post("/admin/groups").loggedIn(admin);
        Http.Chain chain = new Http.Chain();
        new CsrfFilter().doFilter(bad.proxy, bad.response.proxy, chain.proxy);
        assertFalse(chain.called);
        assertEquals(Integer.valueOf(403), bad.response.error);

        Http.Request wrong = Http.post("/admin/groups").loggedIn(admin).param("_csrf", "forged");
        Http.Chain chain2 = new Http.Chain();
        new CsrfFilter().doFilter(wrong.proxy, wrong.response.proxy, chain2.proxy);
        assertFalse(chain2.called);

        Http.Request good = Http.post("/admin/groups").loggedIn(admin).withCsrf();
        Http.Chain chain3 = new Http.Chain();
        new CsrfFilter().doFilter(good.proxy, good.response.proxy, chain3.proxy);
        assertTrue(chain3.called);
    }

    @Test
    @DisplayName("TC-16: GET-запит створює CSRF-токен у сесії")
    void csrfTokenCreatedOnGet() throws Exception {
        Http.Request req = Http.get("/login");
        Http.Chain chain = new Http.Chain();
        new CsrfFilter().doFilter(req.proxy, req.response.proxy, chain.proxy);
        assertTrue(chain.called);
        assertTrue(req.session.attributes.get("csrfToken") != null);
    }

    @Test
    @DisplayName("TC-17: захисні HTTP-заголовки (CSP, X-Frame-Options)")
    void securityHeaders() throws Exception {
        Http.Request req = Http.get("/home").loggedIn(admin);
        Http.Chain chain = new Http.Chain();
        new EncodingFilter().doFilter(req.proxy, req.response.proxy, chain.proxy);
        assertTrue(chain.called);
        assertEquals("DENY", req.response.headers.get("X-Frame-Options"));
        assertTrue(req.response.headers.get("Content-Security-Policy").contains("default-src 'self'"));
        assertEquals("no-store", req.response.headers.get("Cache-Control"));
    }

    @Test
    @DisplayName("AccessPolicy: матриця доступу ролей до розділів")
    void accessMatrix() {
        assertTrue(AccessPolicy.isAllowed("/admin/groups", ua.ntu.dept.model.Role.ADMIN));
        assertFalse(AccessPolicy.isAllowed("/admin/groups", ua.ntu.dept.model.Role.TEACHER));
        assertTrue(AccessPolicy.isAllowed("/staff/students", ua.ntu.dept.model.Role.TEACHER));
        assertFalse(AccessPolicy.isAllowed("/staff/students", ua.ntu.dept.model.Role.STUDENT));
        assertTrue(AccessPolicy.isAllowed("/student/grades", ua.ntu.dept.model.Role.STUDENT));
        assertFalse(AccessPolicy.isAllowed("/student/grades", ua.ntu.dept.model.Role.ADMIN));
        assertTrue(AccessPolicy.isAllowed("/profile/password", ua.ntu.dept.model.Role.STUDENT));
        assertFalse(AccessPolicy.isAllowed("/admin/groups", null));
    }
}
