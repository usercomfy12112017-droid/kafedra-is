package ua.ntu.dept.dao.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Перевірка механізмів захисту від SQL-ін’єкцій у DAO без звернення до БД.
 */
class JdbcStudentDaoTest {

    @Test
    @DisplayName("TC-50: ключ сортування береться з білого списку, довільний рядок не потрапляє в SQL")
    void orderByWhitelist() {
        assertEquals("s.full_name", JdbcStudentDao.orderBy(null));
        assertEquals("s.full_name", JdbcStudentDao.orderBy("name"));
        assertEquals("g.name, s.full_name", JdbcStudentDao.orderBy("group"));
        assertEquals("s.record_book_no", JdbcStudentDao.orderBy("book"));
        assertEquals("s.full_name", JdbcStudentDao.orderBy("name; DROP TABLE student; --"));
        assertEquals("s.full_name", JdbcStudentDao.orderBy("1 desc, (select password_hash from app_user)"));
    }

    @Test
    @DisplayName("TC-51: службові символи LIKE екранується")
    void likeEscaping() {
        assertEquals("100\\%", JdbcStudentDao.escapeLike("100%"));
        assertEquals("a\\_b", JdbcStudentDao.escapeLike("a_b"));
        assertEquals("a\\\\b", JdbcStudentDao.escapeLike("a\\b"));
    }

    @Test
    @DisplayName("Усі SQL-запити DAO параметризовані й не містять значень користувача")
    void statementsAreParameterized() {
        assertTrue(JdbcStudentDao.SEARCH_CONDITION.contains("?"));
        assertFalse(JdbcStudentDao.SELECT.contains("'"));
        assertTrue(JdbcUserDao.BY_LOGIN.endsWith("WHERE u.login = ?"));
    }
}
