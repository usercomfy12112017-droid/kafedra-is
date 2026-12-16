package ua.ntu.dept;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ua.ntu.dept.model.Gradebook;
import ua.ntu.dept.model.GradeScale;
import ua.ntu.dept.model.StudentRecord;
import ua.ntu.dept.service.ForbiddenException;
import ua.ntu.dept.service.GradeService;
import ua.ntu.dept.service.ValidationException;

class GradeServiceTest {

    private Sample sample;
    private GradeService grades;

    @BeforeEach
    void setUp() {
        sample = new Sample();
        grades = sample.services.grades;
    }

    private void save(String score) {
        grades.saveGrade(sample.t1.getId(), sample.a1.getId(), sample.s1.getId(), score, null);
    }

    @Test
    @DisplayName("TC-18: викладач виставляє коректну оцінку своєму студенту")
    void saveValidGrade() {
        grades.saveGrade(sample.t1.getId(), sample.a1.getId(), sample.s1.getId(), " 85 ", "  добре  ");
        assertEquals(1, sample.db.grades.size());
        assertEquals(85, sample.db.grades.get(0).getScore());
        assertEquals("добре", sample.db.grades.get(0).getNote());
        assertEquals(LocalDate.of(2026, 2, 10), sample.db.grades.get(0).getGradeDate());
        assertEquals(sample.t1.getId(), sample.db.grades.get(0).getTeacherId());
    }

    @Test
    @DisplayName("TC-19: граничні значення 0 і 100 допустимі")
    void boundaryValues() {
        save("0");
        assertEquals(0, sample.db.grades.get(0).getScore());
        save("100");
        assertEquals(100, sample.db.grades.get(0).getScore());
    }

    @Test
    @DisplayName("TC-20: некоректні оцінки (101, -5, abc, 85.5, порожня) відхиляються")
    void invalidScores() {
        for (String bad : new String[] {"101", "-5", "abc", "85.5", "", "   ", "1000", "5e1"}) {
            ValidationException e = assertThrows(ValidationException.class, () -> save(bad), "значення: " + bad);
            assertTrue(e.getErrors().containsKey("score"), "значення: " + bad);
        }
        assertTrue(sample.db.grades.isEmpty());
    }

    @Test
    @DisplayName("TC-21: повторне виставлення оновлює наявну оцінку, а не дублює")
    void updateExistingGrade() {
        save("60");
        save("90");
        assertEquals(1, sample.db.grades.size());
        assertEquals(90, sample.db.grades.get(0).getScore());
    }

    @Test
    @DisplayName("TC-22: викладач не може виставляти оцінки за чужим закріпленням (403)")
    void foreignAssignment() {
        assertThrows(ForbiddenException.class,
                () -> grades.saveGrade(sample.t1.getId(), sample.a2.getId(), sample.s3.getId(), "80", null));
        assertThrows(ForbiddenException.class, () -> grades.gradebook(sample.t1.getId(), sample.a2.getId()));
        assertTrue(sample.db.grades.isEmpty());
    }

    @Test
    @DisplayName("TC-23: не можна оцінити студента з іншої групи")
    void studentFromAnotherGroup() {
        assertThrows(ForbiddenException.class,
                () -> grades.saveGrade(sample.t1.getId(), sample.a1.getId(), sample.s3.getId(), "80", null));
    }

    @Test
    @DisplayName("TC-24: видалення оцінки")
    void deleteGrade() {
        save("75");
        grades.deleteGrade(sample.t1.getId(), sample.a1.getId(), sample.s1.getId());
        assertTrue(sample.db.grades.isEmpty());
    }

    @Test
    @DisplayName("TC-25: журнал групи містить усіх студентів, оцінені та неоцінені")
    void gradebookRows() {
        save("88");
        Gradebook book = grades.gradebook(sample.t1.getId(), sample.a1.getId());
        assertEquals(2, book.getRows().size());
        long graded = book.getRows().stream().filter(r -> r.isGraded()).count();
        assertEquals(1L, graded);
        assertEquals("КН-61м", book.getGroup().getName());
    }

    @Test
    @DisplayName("TC-26: успішність студента: середньозважений бал і кредити")
    void studentRecord() {
        // d1: 5 кредитів, d2: 4 кредити; t2 виставляє оцінку з d2 для групи g1 напряму через DAO
        save("90");
        ua.ntu.dept.model.Grade g = new ua.ntu.dept.model.Grade();
        g.setStudentId(sample.s1.getId());
        g.setDisciplineId(sample.d2.getId());
        g.setTeacherId(sample.t2.getId());
        g.setScore(50);
        g.setGradeDate(LocalDate.of(2026, 2, 1));
        sample.db.gradeDao.save(g);

        StudentRecord rec = grades.studentRecord(sample.s1.getId());
        assertEquals(2, rec.getRows().size());
        assertEquals(9, rec.getTotalCredits());
        assertEquals(5, rec.getEarnedCredits());
        assertEquals((90.0 * 5 + 50.0 * 4) / 9, rec.getWeightedAverage(), 0.0001);
    }

    @Test
    @DisplayName("TC-27: студент без оцінок має нульовий середній бал")
    void emptyRecord() {
        StudentRecord rec = grades.studentRecord(sample.s2.getId());
        assertEquals(0, rec.getRows().size());
        assertEquals(0.0, rec.getWeightedAverage(), 0.0001);
    }

    @Test
    @DisplayName("Шкала оцінювання: межі ECTS і національної шкали")
    void gradeScale() {
        assertEquals("A", GradeScale.ects(100));
        assertEquals("A", GradeScale.ects(90));
        assertEquals("B", GradeScale.ects(89));
        assertEquals("B", GradeScale.ects(82));
        assertEquals("C", GradeScale.ects(81));
        assertEquals("C", GradeScale.ects(74));
        assertEquals("D", GradeScale.ects(73));
        assertEquals("D", GradeScale.ects(64));
        assertEquals("E", GradeScale.ects(63));
        assertEquals("E", GradeScale.ects(60));
        assertEquals("FX", GradeScale.ects(59));
        assertEquals("FX", GradeScale.ects(35));
        assertEquals("F", GradeScale.ects(34));
        assertEquals("F", GradeScale.ects(0));
        assertTrue(GradeScale.passed(60));
        assertFalse(GradeScale.passed(59));
        assertEquals("відмінно", GradeScale.national(95, ua.ntu.dept.model.ControlType.EXAM));
        assertEquals("добре", GradeScale.national(80, ua.ntu.dept.model.ControlType.EXAM));
        assertEquals("задовільно", GradeScale.national(61, ua.ntu.dept.model.ControlType.EXAM));
        assertEquals("незадовільно", GradeScale.national(40, ua.ntu.dept.model.ControlType.EXAM));
        assertEquals("зараховано", GradeScale.national(70, ua.ntu.dept.model.ControlType.CREDIT));
        assertEquals("не зараховано", GradeScale.national(50, ua.ntu.dept.model.ControlType.CREDIT));
    }
}
