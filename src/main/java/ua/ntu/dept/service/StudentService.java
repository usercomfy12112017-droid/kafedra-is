package ua.ntu.dept.service;

import java.util.List;

import ua.ntu.dept.dao.DaoException;
import ua.ntu.dept.dao.GroupDao;
import ua.ntu.dept.dao.StudentDao;
import ua.ntu.dept.dao.UserDao;
import ua.ntu.dept.model.Student;
import ua.ntu.dept.util.PasswordHasher;

/**
 * Керування студентами, пошук і сортування.
 */
public class StudentService {

    private final StudentDao studentDao;
    private final GroupDao groupDao;
    private final UserDao userDao;
    private final PasswordHasher hasher;

    public StudentService(StudentDao studentDao, GroupDao groupDao, UserDao userDao, PasswordHasher hasher) {
        this.studentDao = studentDao;
        this.groupDao = groupDao;
        this.userDao = userDao;
        this.hasher = hasher;
    }

    /** Пошук за фрагментом ПІБ або номера залікової книжки з фільтром за групою. */
    public List<Student> search(String query, Long groupId, String sort) {
        String q = query == null ? "" : query.trim();
        if (q.length() > 100) {
            q = q.substring(0, 100);
        }
        return studentDao.search(q, groupId, sort);
    }

    public Student get(long id) {
        return studentDao.findById(id).orElseThrow(() -> new NotFoundException("Студента не знайдено"));
    }

    /** Створення студента разом з обліковим записом. */
    public long create(Student s, String login, String password) {
        normalize(s);
        Check check = baseChecks(s)
                .required("login", login, "Логін")
                .matches("login", login, Check.LOGIN, "Логін: 3–50 символів (латиниця, цифри, . _ -)")
                .password("password", password);
        if (!check.hasErrors() && userDao.findByLogin(login.trim()).isPresent()) {
            check.add("login", "Такий логін уже зайнятий");
        }
        check.throwIfAny();
        try {
            return studentDao.createWithUser(s, login.trim(), hasher.hash(password));
        } catch (DaoException e) {
            throw translate(e);
        }
    }

    public void update(Student s) {
        normalize(s);
        baseChecks(s).throwIfAny();
        get(s.getId());
        try {
            studentDao.update(s);
        } catch (DaoException e) {
            throw translate(e);
        }
    }

    public void delete(long id) {
        get(id);
        studentDao.delete(id);
    }

    private Check baseChecks(Student s) {
        Check check = new Check()
                .required("fullName", s.getFullName(), "ПІБ")
                .matches("fullName", s.getFullName(), Check.PERSON_NAME,
                        "ПІБ: 4–120 символів, лише літери, пробіл, апостроф, крапка, дефіс")
                .required("recordBookNo", s.getRecordBookNo(), "Номер залікової книжки")
                .matches("recordBookNo", s.getRecordBookNo(), Check.CODE,
                        "Номер залікової книжки: 3–20 символів (літери, цифри, дефіс)")
                .matches("email", s.getEmail(), Check.EMAIL, "Некоректна адреса електронної пошти")
                .maxLength("email", s.getEmail(), 120, "Email");
        if (s.getGroupId() == null || groupDao.findById(s.getGroupId()).isEmpty()) {
            check.add("groupId", "Оберіть групу зі списку");
        }
        return check;
    }

    private static void normalize(Student s) {
        if (s.getFullName() != null) {
            s.setFullName(s.getFullName().trim());
        }
        if (s.getRecordBookNo() != null) {
            s.setRecordBookNo(s.getRecordBookNo().trim());
        }
        if (s.getEmail() != null) {
            s.setEmail(s.getEmail().trim());
        }
    }

    private static RuntimeException translate(DaoException e) {
        if (e.isUniqueViolation()) {
            return new ValidationException("recordBookNo", "Студент з таким номером залікової книжки вже існує");
        }
        return e;
    }
}
