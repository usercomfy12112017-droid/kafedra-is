package ua.ntu.dept.dao;

import java.util.List;
import java.util.Optional;

import ua.ntu.dept.model.Student;

/**
 * Доступ до студентів.
 */
public interface StudentDao {

    /**
     * Пошук і сортування студентів.
     *
     * @param query   фрагмент ПІБ або номера залікової книжки (може бути порожнім)
     * @param groupId ідентифікатор групи або {@code null}
     * @param sort    ключ сортування: {@code name}, {@code group} або {@code book}
     */
    List<Student> search(String query, Long groupId, String sort);

    List<Student> findByGroup(long groupId);

    Optional<Student> findById(long id);

    Optional<Student> findByUserId(long userId);

    /** Створює обліковий запис і студента в одній транзакції; повертає id студента. */
    long createWithUser(Student student, String login, String passwordHash);

    void update(Student student);

    /** Видаляє обліковий запис студента разом з його даними та оцінками. */
    void delete(long id);
}
