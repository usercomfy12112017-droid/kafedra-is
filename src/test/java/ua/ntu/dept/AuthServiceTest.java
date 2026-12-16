package ua.ntu.dept;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ua.ntu.dept.model.Role;
import ua.ntu.dept.model.User;
import ua.ntu.dept.service.AuthException;
import ua.ntu.dept.service.AuthService;
import ua.ntu.dept.service.ValidationException;

class AuthServiceTest {

    private Sample sample;
    private AuthService auth;

    @BeforeEach
    void setUp() {
        sample = new Sample();
        auth = sample.services.auth;
    }

    @Test
    @DisplayName("TC-01: вхід викладача з коректними даними")
    void loginOk() {
        User u = auth.authenticate("t.kovalenko", "Teacher2026!");
        assertEquals(Role.TEACHER, u.getRole());
        assertEquals(sample.t1.getId(), u.getProfileId());
        assertNull(u.getPasswordHash(), "хеш пароля не повинен потрапляти в сесію");
    }

    @Test
    @DisplayName("TC-02: неправильний пароль")
    void wrongPassword() {
        AuthException e = assertThrows(AuthException.class, () -> auth.authenticate("t.kovalenko", "wrong"));
        assertEquals("Невірний логін або пароль", e.getMessage());
    }

    @Test
    @DisplayName("TC-03: неіснуючий логін дає те саме повідомлення, що й неправильний пароль")
    void unknownLogin() {
        AuthException e = assertThrows(AuthException.class, () -> auth.authenticate("nobody", "Teacher2026!"));
        assertEquals("Невірний логін або пароль", e.getMessage());
    }

    @Test
    @DisplayName("TC-04: порожні логін і пароль")
    void emptyFields() {
        ValidationException e = assertThrows(ValidationException.class, () -> auth.authenticate("  ", ""));
        assertTrue(e.getErrors().containsKey("login"));
        assertTrue(e.getErrors().containsKey("password"));
    }

    @Test
    @DisplayName("TC-05: вимкнений обліковий запис")
    void disabledAccount() {
        sample.db.addUser("blocked", "Blocked2026!", Role.STUDENT, false);
        assertThrows(AuthException.class, () -> auth.authenticate("blocked", "Blocked2026!"));
    }

    @Test
    @DisplayName("TC-06: SQL-ін’єкція в полі логіна сприймається як звичайний текст")
    void sqlInjectionInLogin() {
        assertThrows(AuthException.class, () -> auth.authenticate("' OR '1'='1' --", "x' OR '1'='1"));
        assertThrows(AuthException.class, () -> auth.authenticate("admin'--", "anything1"));
    }

    @Test
    @DisplayName("TC-07: зміна пароля: невірний поточний, слабкий новий, різні повтори")
    void changePasswordNegative() {
        User u = sample.sessionUserOf("t.kovalenko");
        ValidationException e1 = assertThrows(ValidationException.class,
                () -> auth.changePassword(u, "bad", "NewPass2026", "NewPass2026"));
        assertTrue(e1.getErrors().containsKey("oldPassword"));
        ValidationException e2 = assertThrows(ValidationException.class,
                () -> auth.changePassword(u, "Teacher2026!", "short", "short"));
        assertTrue(e2.getErrors().containsKey("newPassword"));
        ValidationException e3 = assertThrows(ValidationException.class,
                () -> auth.changePassword(u, "Teacher2026!", "NewPass2026", "Other2026"));
        assertTrue(e3.getErrors().containsKey("repeat"));
    }

    @Test
    @DisplayName("TC-08: успішна зміна пароля (новий пароль працює, старий — ні)")
    void changePasswordOk() {
        User u = sample.sessionUserOf("t.kovalenko");
        auth.changePassword(u, "Teacher2026!", "NewPass2026", "NewPass2026");
        assertNotNull(auth.authenticate("t.kovalenko", "NewPass2026"));
        assertThrows(AuthException.class, () -> auth.authenticate("t.kovalenko", "Teacher2026!"));
    }
}
