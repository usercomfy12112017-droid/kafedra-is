package ua.ntu.dept;

import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import ua.ntu.dept.dao.AssignmentDao;
import ua.ntu.dept.dao.DaoException;
import ua.ntu.dept.dao.DisciplineDao;
import ua.ntu.dept.dao.GradeDao;
import ua.ntu.dept.dao.GroupDao;
import ua.ntu.dept.dao.StudentDao;
import ua.ntu.dept.dao.TeacherDao;
import ua.ntu.dept.dao.UserDao;
import ua.ntu.dept.model.Assignment;
import ua.ntu.dept.model.ControlType;
import ua.ntu.dept.model.Discipline;
import ua.ntu.dept.model.Grade;
import ua.ntu.dept.model.GradeRow;
import ua.ntu.dept.model.GroupStat;
import ua.ntu.dept.model.Role;
import ua.ntu.dept.model.SheetRow;
import ua.ntu.dept.model.Student;
import ua.ntu.dept.model.StudentGroup;
import ua.ntu.dept.model.Teacher;
import ua.ntu.dept.model.User;
import ua.ntu.dept.service.AssignmentService;
import ua.ntu.dept.service.AuthService;
import ua.ntu.dept.service.DisciplineService;
import ua.ntu.dept.service.GradeService;
import ua.ntu.dept.service.GroupService;
import ua.ntu.dept.service.Services;
import ua.ntu.dept.service.StudentService;
import ua.ntu.dept.service.TeacherService;
import ua.ntu.dept.util.PasswordHasher;

/**
 * Імітація бази даних у пам’яті для модульних тестів: реалізує всі інтерфейси DAO
 * і відтворює обмеження БД (унікальність, зовнішні ключі, каскадне видалення).
 */
public class FakeDb {

    public static final Clock CLOCK = Clock.fixed(Instant.parse("2026-02-10T10:00:00Z"), ZoneOffset.UTC);

    /** Хешер без криптографії: достатньо для перевірки логіки сервісів. */
    public static final PasswordHasher HASHER = new PasswordHasher() {
        @Override
        public String hash(String plain) {
            return "H(" + plain + ")";
        }

        @Override
        public boolean verify(String plain, String hash) {
            return hash != null && hash.equals("H(" + plain + ")");
        }
    };

    public final List<User> users = new ArrayList<>();
    public final List<StudentGroup> groups = new ArrayList<>();
    public final List<Teacher> teachers = new ArrayList<>();
    public final List<Student> students = new ArrayList<>();
    public final List<Discipline> disciplines = new ArrayList<>();
    public final List<Assignment> assignments = new ArrayList<>();
    public final List<Grade> grades = new ArrayList<>();
    private long seq = 0;

    public final UserDao userDao = new Users();
    public final GroupDao groupDao = new Groups();
    public final DisciplineDao disciplineDao = new Disciplines();
    public final StudentDao studentDao = new Students();
    public final TeacherDao teacherDao = new Teachers();
    public final AssignmentDao assignmentDao = new Assignments();
    public final GradeDao gradeDao = new Grades();

    private long next() {
        return ++seq;
    }

    private static DaoException violation(String state) {
        return new DaoException("violation", new SQLException("test", state));
    }

    // ---------------------------------------------------------------- сервіси

    public Services services() {
        return new Services(
                new AuthService(userDao, HASHER),
                new GroupService(groupDao),
                new DisciplineService(disciplineDao),
                new StudentService(studentDao, groupDao, userDao, HASHER),
                new TeacherService(teacherDao, userDao, HASHER),
                new AssignmentService(assignmentDao, teacherDao, disciplineDao, groupDao),
                new GradeService(gradeDao, assignmentDao, studentDao, disciplineDao, groupDao, CLOCK));
    }

    // ------------------------------------------------------- початкові дані

    public User addUser(String login, String password, Role role, boolean enabled) {
        User u = new User();
        u.setId(next());
        u.setLogin(login);
        u.setPasswordHash(HASHER.hash(password));
        u.setRole(role);
        u.setEnabled(enabled);
        u.setDisplayName(login);
        users.add(u);
        return u;
    }

    public StudentGroup addGroup(String name) {
        StudentGroup g = new StudentGroup();
        g.setId(next());
        g.setName(name);
        g.setCourse(1);
        g.setSpecialty("F3 Комп’ютерні науки");
        groups.add(g);
        return g;
    }

    public Discipline addDiscipline(String name, int credits) {
        Discipline d = new Discipline();
        d.setId(next());
        d.setName(name);
        d.setCredits(credits);
        d.setTotalHours(credits * 30);
        d.setControlType(ControlType.EXAM);
        d.setSemester(1);
        disciplines.add(d);
        return d;
    }

    public Teacher addTeacher(String login, String fullName) {
        User u = addUser(login, "Teacher2026!", Role.TEACHER, true);
        Teacher t = new Teacher();
        t.setId(next());
        t.setUserId(u.getId());
        t.setFullName(fullName);
        t.setPosition("Доцент");
        t.setLogin(login);
        teachers.add(t);
        u.setProfileId(t.getId());
        u.setDisplayName(fullName);
        return t;
    }

    public Student addStudent(String login, String fullName, String book, StudentGroup group) {
        User u = addUser(login, "Student2026!", Role.STUDENT, true);
        Student s = new Student();
        s.setId(next());
        s.setUserId(u.getId());
        s.setGroupId(group.getId());
        s.setGroupName(group.getName());
        s.setFullName(fullName);
        s.setRecordBookNo(book);
        s.setLogin(login);
        students.add(s);
        u.setProfileId(s.getId());
        u.setDisplayName(fullName);
        return s;
    }

    public Assignment addAssignment(Teacher t, Discipline d, StudentGroup g) {
        Assignment a = new Assignment();
        a.setId(next());
        a.setTeacherId(t.getId());
        a.setTeacherName(t.getFullName());
        a.setDisciplineId(d.getId());
        a.setDisciplineName(d.getName());
        a.setGroupId(g.getId());
        a.setGroupName(g.getName());
        assignments.add(a);
        return a;
    }

    // ------------------------------------------------------------ реалізації

    private class Users implements UserDao {
        @Override
        public Optional<User> findByLogin(String login) {
            return users.stream().filter(u -> u.getLogin().equals(login)).findFirst();
        }

        @Override
        public Optional<User> findById(long id) {
            return users.stream().filter(u -> u.getId() == id).findFirst();
        }

        @Override
        public void updatePassword(long userId, String passwordHash) {
            findById(userId).ifPresent(u -> u.setPasswordHash(passwordHash));
        }

        @Override
        public long count() {
            return users.size();
        }
    }

    private class Groups implements GroupDao {
        @Override
        public List<StudentGroup> findAll() {
            return new ArrayList<>(groups);
        }

        @Override
        public Optional<StudentGroup> findById(long id) {
            return groups.stream().filter(g -> g.getId() == id).findFirst();
        }

        @Override
        public long create(StudentGroup g) {
            if (groups.stream().anyMatch(x -> x.getName().equals(g.getName()))) {
                throw violation(DaoException.UNIQUE_VIOLATION);
            }
            g.setId(next());
            groups.add(g);
            return g.getId();
        }

        @Override
        public void update(StudentGroup g) {
            if (groups.stream().anyMatch(x -> x.getName().equals(g.getName()) && !x.getId().equals(g.getId()))) {
                throw violation(DaoException.UNIQUE_VIOLATION);
            }
            findById(g.getId()).ifPresent(x -> {
                x.setName(g.getName());
                x.setCourse(g.getCourse());
                x.setSpecialty(g.getSpecialty());
            });
        }

        @Override
        public void delete(long id) {
            if (students.stream().anyMatch(s -> s.getGroupId() == id)) {
                throw violation(DaoException.FOREIGN_KEY_VIOLATION);
            }
            groups.removeIf(g -> g.getId() == id);
            assignments.removeIf(a -> a.getGroupId() == id);
        }
    }

    private class Disciplines implements DisciplineDao {
        @Override
        public List<Discipline> findAll() {
            return new ArrayList<>(disciplines);
        }

        @Override
        public Optional<Discipline> findById(long id) {
            return disciplines.stream().filter(d -> d.getId() == id).findFirst();
        }

        @Override
        public long create(Discipline d) {
            if (disciplines.stream().anyMatch(x -> x.getName().equals(d.getName()))) {
                throw violation(DaoException.UNIQUE_VIOLATION);
            }
            d.setId(next());
            disciplines.add(d);
            return d.getId();
        }

        @Override
        public void update(Discipline d) {
            findById(d.getId()).ifPresent(x -> {
                x.setName(d.getName());
                x.setCredits(d.getCredits());
                x.setTotalHours(d.getTotalHours());
                x.setControlType(d.getControlType());
                x.setSemester(d.getSemester());
            });
        }

        @Override
        public void delete(long id) {
            disciplines.removeIf(d -> d.getId() == id);
            assignments.removeIf(a -> a.getDisciplineId() == id);
            grades.removeIf(g -> g.getDisciplineId() == id);
        }
    }

    private class Students implements StudentDao {
        @Override
        public List<Student> search(String query, Long groupId, String sort) {
            String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
            List<Student> result = new ArrayList<>();
            for (Student s : students) {
                boolean matches = q.isEmpty()
                        || s.getFullName().toLowerCase(Locale.ROOT).contains(q)
                        || s.getRecordBookNo().toLowerCase(Locale.ROOT).contains(q);
                if (matches && (groupId == null || groupId.equals(s.getGroupId()))) {
                    result.add(s);
                }
            }
            result.sort((a, b) -> a.getFullName().compareTo(b.getFullName()));
            return result;
        }

        @Override
        public List<Student> findByGroup(long groupId) {
            List<Student> result = new ArrayList<>();
            for (Student s : students) {
                if (s.getGroupId() == groupId) {
                    result.add(s);
                }
            }
            return result;
        }

        @Override
        public Optional<Student> findById(long id) {
            return students.stream().filter(s -> s.getId() == id).findFirst();
        }

        @Override
        public Optional<Student> findByUserId(long userId) {
            return students.stream().filter(s -> s.getUserId() == userId).findFirst();
        }

        @Override
        public long createWithUser(Student s, String login, String passwordHash) {
            if (users.stream().anyMatch(u -> u.getLogin().equals(login))
                    || students.stream().anyMatch(x -> x.getRecordBookNo().equals(s.getRecordBookNo()))) {
                throw violation(DaoException.UNIQUE_VIOLATION);
            }
            User u = new User();
            u.setId(next());
            u.setLogin(login);
            u.setPasswordHash(passwordHash);
            u.setRole(Role.STUDENT);
            u.setEnabled(true);
            users.add(u);
            s.setId(next());
            s.setUserId(u.getId());
            s.setLogin(login);
            students.add(s);
            return s.getId();
        }

        @Override
        public void update(Student s) {
            if (students.stream().anyMatch(x -> x.getRecordBookNo().equals(s.getRecordBookNo())
                    && !x.getId().equals(s.getId()))) {
                throw violation(DaoException.UNIQUE_VIOLATION);
            }
            findById(s.getId()).ifPresent(x -> {
                x.setGroupId(s.getGroupId());
                x.setFullName(s.getFullName());
                x.setRecordBookNo(s.getRecordBookNo());
                x.setEmail(s.getEmail());
            });
        }

        @Override
        public void delete(long id) {
            findById(id).ifPresent(s -> {
                users.removeIf(u -> u.getId().equals(s.getUserId()));
                grades.removeIf(g -> g.getStudentId() == id);
                students.remove(s);
            });
        }
    }

    private class Teachers implements TeacherDao {
        @Override
        public List<Teacher> findAll() {
            return new ArrayList<>(teachers);
        }

        @Override
        public Optional<Teacher> findById(long id) {
            return teachers.stream().filter(t -> t.getId() == id).findFirst();
        }

        @Override
        public Optional<Teacher> findByUserId(long userId) {
            return teachers.stream().filter(t -> t.getUserId() == userId).findFirst();
        }

        @Override
        public long createWithUser(Teacher t, String login, String passwordHash) {
            if (users.stream().anyMatch(u -> u.getLogin().equals(login))) {
                throw violation(DaoException.UNIQUE_VIOLATION);
            }
            User u = new User();
            u.setId(next());
            u.setLogin(login);
            u.setPasswordHash(passwordHash);
            u.setRole(Role.TEACHER);
            u.setEnabled(true);
            users.add(u);
            t.setId(next());
            t.setUserId(u.getId());
            teachers.add(t);
            return t.getId();
        }

        @Override
        public void update(Teacher t) {
            findById(t.getId()).ifPresent(x -> {
                x.setFullName(t.getFullName());
                x.setPosition(t.getPosition());
                x.setDegree(t.getDegree());
                x.setEmail(t.getEmail());
            });
        }

        @Override
        public void delete(long id) {
            if (grades.stream().anyMatch(g -> g.getTeacherId() == id)) {
                throw violation(DaoException.FOREIGN_KEY_VIOLATION);
            }
            teachers.removeIf(t -> t.getId() == id);
            assignments.removeIf(a -> a.getTeacherId() == id);
        }
    }

    private class Assignments implements AssignmentDao {
        @Override
        public List<Assignment> findAll() {
            return new ArrayList<>(assignments);
        }

        @Override
        public List<Assignment> findByTeacher(long teacherId) {
            List<Assignment> result = new ArrayList<>();
            for (Assignment a : assignments) {
                if (a.getTeacherId() == teacherId) {
                    result.add(a);
                }
            }
            return result;
        }

        @Override
        public Optional<Assignment> findById(long id) {
            return assignments.stream().filter(a -> a.getId() == id).findFirst();
        }

        @Override
        public long create(Assignment a) {
            if (assignments.stream().anyMatch(x -> x.getDisciplineId().equals(a.getDisciplineId())
                    && x.getGroupId().equals(a.getGroupId()))) {
                throw violation(DaoException.UNIQUE_VIOLATION);
            }
            a.setId(next());
            assignments.add(a);
            return a.getId();
        }

        @Override
        public void delete(long id) {
            assignments.removeIf(a -> a.getId() == id);
        }
    }

    private class Grades implements GradeDao {
        @Override
        public List<GradeRow> findByStudent(long studentId) {
            List<GradeRow> rows = new ArrayList<>();
            for (Grade g : grades) {
                if (g.getStudentId() != studentId) {
                    continue;
                }
                Discipline d = disciplines.stream().filter(x -> x.getId().equals(g.getDisciplineId())).findFirst().get();
                Teacher t = teachers.stream().filter(x -> x.getId().equals(g.getTeacherId())).findFirst().get();
                GradeRow r = new GradeRow();
                r.setDisciplineId(d.getId());
                r.setDisciplineName(d.getName());
                r.setCredits(d.getCredits());
                r.setControlType(d.getControlType());
                r.setSemester(d.getSemester());
                r.setScore(g.getScore());
                r.setGradeDate(g.getGradeDate());
                r.setTeacherName(t.getFullName());
                r.setNote(g.getNote());
                rows.add(r);
            }
            return rows;
        }

        @Override
        public List<SheetRow> findSheet(long groupId, long disciplineId) {
            List<SheetRow> rows = new ArrayList<>();
            for (Student s : students) {
                if (s.getGroupId() != groupId) {
                    continue;
                }
                SheetRow r = new SheetRow();
                r.setStudentId(s.getId());
                r.setStudentName(s.getFullName());
                r.setRecordBookNo(s.getRecordBookNo());
                for (Grade g : grades) {
                    if (g.getStudentId().equals(s.getId()) && g.getDisciplineId() == disciplineId) {
                        r.setScore(g.getScore());
                        r.setGradeDate(g.getGradeDate());
                        r.setNote(g.getNote());
                    }
                }
                rows.add(r);
            }
            return rows;
        }

        @Override
        public void save(Grade g) {
            grades.removeIf(x -> x.getStudentId().equals(g.getStudentId())
                    && x.getDisciplineId().equals(g.getDisciplineId()));
            g.setId(next());
            grades.add(g);
        }

        @Override
        public void delete(long studentId, long disciplineId) {
            grades.removeIf(x -> x.getStudentId() == studentId && x.getDisciplineId() == disciplineId);
        }

        @Override
        public List<GroupStat> findStatistics() {
            return new ArrayList<>();
        }
    }
}
