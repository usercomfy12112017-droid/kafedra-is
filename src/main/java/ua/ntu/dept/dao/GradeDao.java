package ua.ntu.dept.dao;

import java.util.List;

import ua.ntu.dept.model.Grade;
import ua.ntu.dept.model.GradeRow;
import ua.ntu.dept.model.GroupStat;
import ua.ntu.dept.model.SheetRow;

/**
 * Доступ до оцінок.
 */
public interface GradeDao {

    /** Усі оцінки студента (для сторінки успішності). */
    List<GradeRow> findByStudent(long studentId);

    /** Відомість: усі студенти групи з оцінкою (або null) з дисципліни. */
    List<SheetRow> findSheet(long groupId, long disciplineId);

    /** Створює оцінку або оновлює наявну (унікальність за парою студент – дисципліна). */
    void save(Grade grade);

    void delete(long studentId, long disciplineId);

    /** Зведена статистика успішності за групами та дисциплінами. */
    List<GroupStat> findStatistics();
}
