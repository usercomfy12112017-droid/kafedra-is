package ua.ntu.dept.service;

import java.util.List;

import ua.ntu.dept.dao.DaoException;
import ua.ntu.dept.dao.TeacherDao;
import ua.ntu.dept.dao.UserDao;
import ua.ntu.dept.model.Teacher;
import ua.ntu.dept.util.PasswordHasher;

/**
 * Керування викладачами.
 */
public class TeacherService {

    private final TeacherDao teacherDao;
    private final UserDao userDao;
    private final PasswordHasher hasher;

    public TeacherService(TeacherDao teacherDao, UserDao userDao, PasswordHasher hasher) {
        this.teacherDao = teacherDao;
        this.userDao = userDao;
        this.hasher = hasher;
    }

    public List<Teacher> findAll() {
        return teacherDao.findAll();
    }

    public Teacher get(long id) {
        return teacherDao.findById(id).orElseThrow(() -> new NotFoundException("Викладача не знайдено"));
    }

    public long create(Teacher t, String login, String password) {
        normalize(t);
        Check check = baseChecks(t)
                .required("login", login, "Логін")
                .matches("login", login, Check.LOGIN, "Логін: 3–50 символів (латиниця, цифри, . _ -)")
                .password("password", password);
        if (!check.hasErrors() && userDao.findByLogin(login.trim()).isPresent()) {
            check.add("login", "Такий логін уже зайнятий");
        }
        check.throwIfAny();
        return teacherDao.createWithUser(t, login.trim(), hasher.hash(password));
    }

    public void update(Teacher t) {
        normalize(t);
        baseChecks(t).throwIfAny();
        get(t.getId());
        teacherDao.update(t);
    }

    public void delete(long id) {
        get(id);
        try {
            teacherDao.delete(id);
        } catch (DaoException e) {
            if (e.isForeignKeyViolation()) {
                throw new BusinessException("Викладача не можна видалити: він виставив оцінки студентам");
            }
            throw e;
        }
    }

    private Check baseChecks(Teacher t) {
        return new Check()
                .required("fullName", t.getFullName(), "ПІБ")
                .matches("fullName", t.getFullName(), Check.PERSON_NAME,
                        "ПІБ: 4–120 символів, лише літери, пробіл, апостроф, крапка, дефіс")
                .required("position", t.getPosition(), "Посада")
                .maxLength("position", t.getPosition(), 60, "Посада")
                .maxLength("degree", t.getDegree(), 60, "Науковий ступінь")
                .matches("email", t.getEmail(), Check.EMAIL, "Некоректна адреса електронної пошти")
                .maxLength("email", t.getEmail(), 120, "Email");
    }

    private static void normalize(Teacher t) {
        if (t.getFullName() != null) {
            t.setFullName(t.getFullName().trim());
        }
        if (t.getPosition() != null) {
            t.setPosition(t.getPosition().trim());
        }
        if (t.getDegree() != null) {
            t.setDegree(t.getDegree().trim());
        }
        if (t.getEmail() != null) {
            t.setEmail(t.getEmail().trim());
        }
    }
}
