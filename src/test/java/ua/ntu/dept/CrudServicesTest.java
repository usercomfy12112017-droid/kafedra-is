package ua.ntu.dept;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ua.ntu.dept.model.ControlType;
import ua.ntu.dept.model.Discipline;
import ua.ntu.dept.model.Student;
import ua.ntu.dept.model.StudentGroup;
import ua.ntu.dept.model.Teacher;
import ua.ntu.dept.service.BusinessException;
import ua.ntu.dept.service.NotFoundException;
import ua.ntu.dept.service.ValidationException;

class CrudServicesTest {

    private Sample sample;

    @BeforeEach
    void setUp() {
        sample = new Sample();
    }

    private Student newStudent() {
        Student s = new Student();
        s.setFullName("Бойко Олена Ігорівна");
        s.setGroupId(sample.g1.getId());
        s.setRecordBookNo("КН61-010");
        s.setEmail("boyko@student.example");
        return s;
    }

    // ------------------------------------------------------------ студенти

    @Test
    @DisplayName("TC-28: створення студента разом з обліковим записом; пароль зберігається лише як хеш")
    void createStudent() {
        long id = sample.services.students.create(newStudent(), "s.boyko", "Student2026!");
        Student saved = sample.services.students.get(id);
        assertEquals("Бойко Олена Ігорівна", saved.getFullName());
        String hash = sample.db.userDao.findByLogin("s.boyko").orElseThrow().getPasswordHash();
        assertNotNull(hash);
        assertFalse(hash.equals("Student2026!"), "пароль не зберігається у відкритому вигляді");
        assertTrue(hash.startsWith("H("), "пароль пропущено через хешер");
    }

    @Test
    @DisplayName("TC-29: валідація студента: порожнє ПІБ, некоректний email, слабкий пароль, невірна група")
    void studentValidation() {
        Student s = newStudent();
        s.setFullName("");
        s.setEmail("not-an-email");
        s.setGroupId(9999L);
        ValidationException e = assertThrows(ValidationException.class,
                () -> sample.services.students.create(s, "s.boyko", "weak"));
        assertTrue(e.getErrors().containsKey("fullName"));
        assertTrue(e.getErrors().containsKey("email"));
        assertTrue(e.getErrors().containsKey("groupId"));
        assertTrue(e.getErrors().containsKey("password"));
        assertEquals(3, sample.db.students.size(), "студента не створено");
    }

    @Test
    @DisplayName("TC-30: дублікат логіна та номера залікової книжки")
    void studentDuplicates() {
        ValidationException e1 = assertThrows(ValidationException.class,
                () -> sample.services.students.create(newStudent(), "s.melnyk", "Student2026!"));
        assertTrue(e1.getErrors().containsKey("login"));

        Student dup = newStudent();
        dup.setRecordBookNo("КН61-001");
        ValidationException e2 = assertThrows(ValidationException.class,
                () -> sample.services.students.create(dup, "s.new", "Student2026!"));
        assertTrue(e2.getErrors().containsKey("recordBookNo"));
    }

    @Test
    @DisplayName("TC-31: редагування студента")
    void updateStudent() {
        Student s = sample.services.students.get(sample.s1.getId());
        s.setFullName("Мельник Богдан Іванович");
        s.setGroupId(sample.g2.getId());
        sample.services.students.update(s);
        Student reread = sample.services.students.get(sample.s1.getId());
        assertEquals("Мельник Богдан Іванович", reread.getFullName());
        assertEquals(sample.g2.getId(), reread.getGroupId());
    }

    @Test
    @DisplayName("TC-32: видалення студента видаляє його оцінки та обліковий запис")
    void deleteStudent() {
        sample.services.grades.saveGrade(sample.t1.getId(), sample.a1.getId(), sample.s1.getId(), "77", null);
        sample.services.students.delete(sample.s1.getId());
        assertTrue(sample.db.grades.isEmpty());
        assertFalse(sample.db.userDao.findByLogin("s.melnyk").isPresent());
        assertThrows(NotFoundException.class, () -> sample.services.students.get(sample.s1.getId()));
    }

    @Test
    @DisplayName("TC-33: пошук студента за ПІБ, номером залікової, групою; службові символи не ламають пошук")
    void searchStudents() {
        assertEquals(1, sample.services.students.search("мельн", null, "name").size());
        assertEquals(1, sample.services.students.search("КН62-001", null, "book").size());
        assertEquals(2, sample.services.students.search("", sample.g1.getId(), "group").size());
        assertEquals(3, sample.services.students.search(null, null, null).size());
        List<Student> none = sample.services.students.search("' OR 1=1 --; DROP TABLE student;", null, "name");
        assertTrue(none.isEmpty());
        assertEquals(0, sample.services.students.search("50%_", null, "name").size());
    }

    // --------------------------------------------------------------- групи

    @Test
    @DisplayName("TC-34: група: створення, дублікат назви, некоректний курс")
    void groups() {
        StudentGroup g = new StudentGroup();
        g.setName("КН-71м");
        g.setCourse(2);
        g.setSpecialty("F3 Комп’ютерні науки");
        sample.services.groups.save(g);
        assertNotNull(g.getId());

        StudentGroup dup = new StudentGroup();
        dup.setName("КН-71м");
        dup.setCourse(2);
        dup.setSpecialty("F3");
        ValidationException e = assertThrows(ValidationException.class, () -> sample.services.groups.save(dup));
        assertTrue(e.getErrors().containsKey("name"));

        for (int bad : new int[] {0, 7, -1}) {
            StudentGroup x = new StudentGroup();
            x.setName("КН-9" + bad);
            x.setCourse(bad);
            x.setSpecialty("F3");
            ValidationException ve = assertThrows(ValidationException.class, () -> sample.services.groups.save(x));
            assertTrue(ve.getErrors().containsKey("course"));
        }
    }

    @Test
    @DisplayName("TC-35: групу зі студентами видалити не можна")
    void deleteNonEmptyGroup() {
        BusinessException e = assertThrows(BusinessException.class, () -> sample.services.groups.delete(sample.g1.getId()));
        assertTrue(e.getMessage().contains("студенти"));
        assertEquals(2, sample.db.groups.size());
    }

    // ---------------------------------------------------------- дисципліни

    @Test
    @DisplayName("TC-36: дисципліна: створення, некоректні кредити/години/семестр")
    void disciplines() {
        Discipline d = new Discipline();
        d.setName("Хмарні технології");
        d.setCredits(4);
        d.setTotalHours(120);
        d.setControlType(ControlType.CREDIT);
        d.setSemester(3);
        sample.services.disciplines.save(d);
        assertNotNull(d.getId());

        Discipline bad = new Discipline();
        bad.setName("Погана");
        bad.setCredits(0);
        bad.setTotalHours(0);
        bad.setSemester(13);
        ValidationException e = assertThrows(ValidationException.class, () -> sample.services.disciplines.save(bad));
        assertTrue(e.getErrors().containsKey("credits"));
        assertTrue(e.getErrors().containsKey("totalHours"));
        assertTrue(e.getErrors().containsKey("controlType"));
        assertTrue(e.getErrors().containsKey("semester"));
    }

    // -------------------------------------------------------- закріплення

    @Test
    @DisplayName("TC-37: закріплення: дублікат (дисципліна + група) і неіснуючі ідентифікатори")
    void assignments() {
        ValidationException dup = assertThrows(ValidationException.class,
                () -> sample.services.assignments.create(sample.t2.getId(), sample.d1.getId(), sample.g1.getId()));
        assertTrue(dup.getMessage().contains("вже призначено"));

        ValidationException missing = assertThrows(ValidationException.class,
                () -> sample.services.assignments.create(null, 9999L, null));
        assertEquals(3, missing.getErrors().size());

        sample.services.assignments.create(sample.t2.getId(), sample.d1.getId(), sample.g2.getId());
        assertEquals(3, sample.db.assignments.size());
    }

    // ------------------------------------------------------------ викладачі

    @Test
    @DisplayName("TC-38: викладача з виставленими оцінками видалити не можна")
    void deleteTeacherWithGrades() {
        sample.services.grades.saveGrade(sample.t1.getId(), sample.a1.getId(), sample.s1.getId(), "90", null);
        assertThrows(BusinessException.class, () -> sample.services.teachers.delete(sample.t1.getId()));
        Teacher free = sample.services.teachers.get(sample.t2.getId());
        sample.services.teachers.delete(free.getId());
        assertEquals(1, sample.db.teachers.size());
    }
}
