package ua.ntu.dept.dao;

import java.util.List;
import java.util.Optional;

import ua.ntu.dept.model.Teacher;

/**
 * Доступ до викладачів.
 */
public interface TeacherDao {

    List<Teacher> findAll();

    Optional<Teacher> findById(long id);

    Optional<Teacher> findByUserId(long userId);

    /** Створює обліковий запис і викладача в одній транзакції; повертає id викладача. */
    long createWithUser(Teacher teacher, String login, String passwordHash);

    void update(Teacher teacher);

    void delete(long id);
}
