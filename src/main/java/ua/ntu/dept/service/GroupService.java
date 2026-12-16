package ua.ntu.dept.service;

import java.util.List;

import ua.ntu.dept.dao.DaoException;
import ua.ntu.dept.dao.GroupDao;
import ua.ntu.dept.model.StudentGroup;

/**
 * Керування навчальними групами.
 */
public class GroupService {

    private final GroupDao groupDao;

    public GroupService(GroupDao groupDao) {
        this.groupDao = groupDao;
    }

    public List<StudentGroup> findAll() {
        return groupDao.findAll();
    }

    public StudentGroup get(long id) {
        return groupDao.findById(id).orElseThrow(() -> new NotFoundException("Групу не знайдено"));
    }

    public void save(StudentGroup group) {
        if (group.getName() != null) {
            group.setName(group.getName().trim());
        }
        if (group.getSpecialty() != null) {
            group.setSpecialty(group.getSpecialty().trim());
        }
        new Check()
                .required("name", group.getName(), "Назва групи")
                .maxLength("name", group.getName(), 20, "Назва групи")
                .range("course", group.getCourse(), 1, 6, "Курс")
                .required("specialty", group.getSpecialty(), "Спеціальність")
                .maxLength("specialty", group.getSpecialty(), 100, "Спеціальність")
                .throwIfAny();
        try {
            if (group.getId() == null) {
                group.setId(groupDao.create(group));
            } else {
                get(group.getId());
                groupDao.update(group);
            }
        } catch (DaoException e) {
            if (e.isUniqueViolation()) {
                throw new ValidationException("name", "Група з такою назвою вже існує");
            }
            throw e;
        }
    }

    public void delete(long id) {
        get(id);
        try {
            groupDao.delete(id);
        } catch (DaoException e) {
            if (e.isForeignKeyViolation()) {
                throw new BusinessException("Групу не можна видалити, поки в ній є студенти");
            }
            throw e;
        }
    }
}
