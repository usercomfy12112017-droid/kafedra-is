package ua.ntu.dept.service;

import java.time.Clock;

import javax.sql.DataSource;

import ua.ntu.dept.dao.jdbc.JdbcAssignmentDao;
import ua.ntu.dept.dao.jdbc.JdbcDisciplineDao;
import ua.ntu.dept.dao.jdbc.JdbcGradeDao;
import ua.ntu.dept.dao.jdbc.JdbcGroupDao;
import ua.ntu.dept.dao.jdbc.JdbcStudentDao;
import ua.ntu.dept.dao.jdbc.JdbcTeacherDao;
import ua.ntu.dept.dao.jdbc.JdbcUserDao;
import ua.ntu.dept.util.BcryptPasswordHasher;
import ua.ntu.dept.util.PasswordHasher;

/**
 * Контейнер сервісів застосунку. Створюється один раз при запуску
 * ({@code AppContextListener}) і зберігається в {@code ServletContext}.
 */
public class Services {

    /** Ім’я атрибута ServletContext. */
    public static final String KEY = "services";

    public final AuthService auth;
    public final GroupService groups;
    public final DisciplineService disciplines;
    public final StudentService students;
    public final TeacherService teachers;
    public final AssignmentService assignments;
    public final GradeService grades;

    public Services(AuthService auth, GroupService groups, DisciplineService disciplines,
                    StudentService students, TeacherService teachers,
                    AssignmentService assignments, GradeService grades) {
        this.auth = auth;
        this.groups = groups;
        this.disciplines = disciplines;
        this.students = students;
        this.teachers = teachers;
        this.assignments = assignments;
        this.grades = grades;
    }

    /** Збирає повний набір сервісів з JDBC-реалізаціями DAO. */
    public static Services create(DataSource ds) {
        PasswordHasher hasher = new BcryptPasswordHasher();
        JdbcUserDao userDao = new JdbcUserDao(ds);
        JdbcGroupDao groupDao = new JdbcGroupDao(ds);
        JdbcDisciplineDao disciplineDao = new JdbcDisciplineDao(ds);
        JdbcStudentDao studentDao = new JdbcStudentDao(ds);
        JdbcTeacherDao teacherDao = new JdbcTeacherDao(ds);
        JdbcAssignmentDao assignmentDao = new JdbcAssignmentDao(ds);
        JdbcGradeDao gradeDao = new JdbcGradeDao(ds);
        return new Services(
                new AuthService(userDao, hasher),
                new GroupService(groupDao),
                new DisciplineService(disciplineDao),
                new StudentService(studentDao, groupDao, userDao, hasher),
                new TeacherService(teacherDao, userDao, hasher),
                new AssignmentService(assignmentDao, teacherDao, disciplineDao, groupDao),
                new GradeService(gradeDao, assignmentDao, studentDao, disciplineDao, groupDao,
                        Clock.systemDefaultZone()));
    }
}
