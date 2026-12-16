package ua.ntu.dept.dao;

import java.util.List;
import java.util.Optional;

import ua.ntu.dept.model.Assignment;

/**
 * Доступ до закріплень «викладач – дисципліна – група».
 */
public interface AssignmentDao {

    List<Assignment> findAll();

    List<Assignment> findByTeacher(long teacherId);

    Optional<Assignment> findById(long id);

    long create(Assignment assignment);

    void delete(long id);
}
