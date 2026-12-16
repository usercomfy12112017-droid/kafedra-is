package ua.ntu.dept.service;

import java.util.List;

import ua.ntu.dept.dao.DaoException;
import ua.ntu.dept.dao.DisciplineDao;
import ua.ntu.dept.model.Discipline;

/**
 * Керування навчальними дисциплінами.
 */
public class DisciplineService {

    private final DisciplineDao disciplineDao;

    public DisciplineService(DisciplineDao disciplineDao) {
        this.disciplineDao = disciplineDao;
    }

    public List<Discipline> findAll() {
        return disciplineDao.findAll();
    }

    public Discipline get(long id) {
        return disciplineDao.findById(id).orElseThrow(() -> new NotFoundException("Дисципліну не знайдено"));
    }

    public void save(Discipline d) {
        if (d.getName() != null) {
            d.setName(d.getName().trim());
        }
        new Check()
                .required("name", d.getName(), "Назва дисципліни")
                .maxLength("name", d.getName(), 150, "Назва дисципліни")
                .range("credits", d.getCredits(), 1, 30, "Кредити ECTS")
                .range("totalHours", d.getTotalHours(), 1, 900, "Кількість годин")
                .isTrue("controlType", d.getControlType() != null, "Оберіть форму контролю")
                .range("semester", d.getSemester(), 1, 12, "Семестр")
                .throwIfAny();
        try {
            if (d.getId() == null) {
                d.setId(disciplineDao.create(d));
            } else {
                get(d.getId());
                disciplineDao.update(d);
            }
        } catch (DaoException e) {
            if (e.isUniqueViolation()) {
                throw new ValidationException("name", "Дисципліна з такою назвою вже існує");
            }
            throw e;
        }
    }

    public void delete(long id) {
        get(id);
        disciplineDao.delete(id);
    }
}
