package ua.ntu.dept.dao;

import java.util.List;
import java.util.Optional;

import ua.ntu.dept.model.StudentGroup;

/**
 * Доступ до навчальних груп.
 */
public interface GroupDao {

    List<StudentGroup> findAll();

    Optional<StudentGroup> findById(long id);

    long create(StudentGroup group);

    void update(StudentGroup group);

    void delete(long id);
}
