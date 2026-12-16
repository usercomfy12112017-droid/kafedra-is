package ua.ntu.dept.service;

import java.util.List;

import ua.ntu.dept.dao.AssignmentDao;
import ua.ntu.dept.dao.DaoException;
import ua.ntu.dept.dao.DisciplineDao;
import ua.ntu.dept.dao.GroupDao;
import ua.ntu.dept.dao.TeacherDao;
import ua.ntu.dept.model.Assignment;

/**
 * Закріплення викладачів за дисциплінами та групами.
 */
public class AssignmentService {

    private final AssignmentDao assignmentDao;
    private final TeacherDao teacherDao;
    private final DisciplineDao disciplineDao;
    private final GroupDao groupDao;

    public AssignmentService(AssignmentDao assignmentDao, TeacherDao teacherDao,
                             DisciplineDao disciplineDao, GroupDao groupDao) {
        this.assignmentDao = assignmentDao;
        this.teacherDao = teacherDao;
        this.disciplineDao = disciplineDao;
        this.groupDao = groupDao;
    }

    public List<Assignment> findAll() {
        return assignmentDao.findAll();
    }

    public List<Assignment> findByTeacher(long teacherId) {
        return assignmentDao.findByTeacher(teacherId);
    }

    public void create(Long teacherId, Long disciplineId, Long groupId) {
        Check check = new Check();
        if (teacherId == null || teacherDao.findById(teacherId).isEmpty()) {
            check.add("teacherId", "Оберіть викладача");
        }
        if (disciplineId == null || disciplineDao.findById(disciplineId).isEmpty()) {
            check.add("disciplineId", "Оберіть дисципліну");
        }
        if (groupId == null || groupDao.findById(groupId).isEmpty()) {
            check.add("groupId", "Оберіть групу");
        }
        check.throwIfAny();
        Assignment a = new Assignment();
        a.setTeacherId(teacherId);
        a.setDisciplineId(disciplineId);
        a.setGroupId(groupId);
        try {
            assignmentDao.create(a);
        } catch (DaoException e) {
            if (e.isUniqueViolation()) {
                throw new ValidationException(ValidationException.FORM,
                        "Для цієї дисципліни в цій групі викладача вже призначено");
            }
            throw e;
        }
    }

    public void delete(long id) {
        assignmentDao.findById(id).orElseThrow(() -> new NotFoundException("Закріплення не знайдено"));
        assignmentDao.delete(id);
    }
}
