package ua.ntu.dept.dao;

import java.util.List;
import java.util.Optional;

import ua.ntu.dept.model.Discipline;

/**
 * Доступ до навчальних дисциплін.
 */
public interface DisciplineDao {

    List<Discipline> findAll();

    Optional<Discipline> findById(long id);

    long create(Discipline discipline);

    void update(Discipline discipline);

    void delete(long id);
}
