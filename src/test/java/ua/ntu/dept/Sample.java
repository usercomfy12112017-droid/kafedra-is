package ua.ntu.dept;

import ua.ntu.dept.model.Assignment;
import ua.ntu.dept.model.Discipline;
import ua.ntu.dept.model.Role;
import ua.ntu.dept.model.Student;
import ua.ntu.dept.model.StudentGroup;
import ua.ntu.dept.model.Teacher;
import ua.ntu.dept.model.User;
import ua.ntu.dept.service.Services;

/**
 * Типовий набір тестових даних: дві групи, дві дисципліни, двоє викладачів,
 * троє студентів і два закріплення.
 */
public class Sample {

    public final FakeDb db = new FakeDb();
    public final Services services;

    public final StudentGroup g1;
    public final StudentGroup g2;
    public final Discipline d1;
    public final Discipline d2;
    public final Teacher t1;
    public final Teacher t2;
    public final Student s1;
    public final Student s2;
    public final Student s3;
    public final Assignment a1;
    public final Assignment a2;
    public final User admin;

    public Sample() {
        admin = db.addUser("admin", "Admin2026!", Role.ADMIN, true);
        g1 = db.addGroup("КН-61м");
        g2 = db.addGroup("КН-62м");
        d1 = db.addDiscipline("Технології створення ПЗ", 5);
        d2 = db.addDiscipline("Методи оптимізації", 4);
        t1 = db.addTeacher("t.kovalenko", "Коваленко Олександр Петрович");
        t2 = db.addTeacher("t.shevchuk", "Шевчук Ірина Миколаївна");
        s1 = db.addStudent("s.melnyk", "Мельник Богдан Олегович", "КН61-001", g1);
        s2 = db.addStudent("s.tkachenko", "Ткаченко Софія Андріївна", "КН61-002", g1);
        s3 = db.addStudent("s.kravets", "Кравець Марія Сергіївна", "КН62-001", g2);
        a1 = db.addAssignment(t1, d1, g1);
        a2 = db.addAssignment(t2, d2, g2);
        services = db.services();
    }

    /** Користувач, як він зберігається в сесії після входу. */
    public User sessionUserOf(String login) {
        return db.userDao.findByLogin(login).orElseThrow().toSessionUser();
    }
}
