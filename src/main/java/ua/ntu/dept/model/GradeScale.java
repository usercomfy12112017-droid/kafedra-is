package ua.ntu.dept.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Переведення 100-бальної оцінки в шкалу ECTS і національну шкалу.
 * Межі збігаються з таблицею 10.2 методичних вказівок.
 */
public final class GradeScale {

    /** Мінімальна кількість балів для успішного складання. */
    public static final int PASS_SCORE = 60;

    private GradeScale() {
    }

    public static String ects(int score) {
        if (score >= 90) {
            return "A";
        } else if (score >= 82) {
            return "B";
        } else if (score >= 74) {
            return "C";
        } else if (score >= 64) {
            return "D";
        } else if (score >= 60) {
            return "E";
        } else if (score >= 35) {
            return "FX";
        }
        return "F";
    }

    public static String national(int score, ControlType type) {
        if (type == ControlType.CREDIT) {
            return score >= PASS_SCORE ? "зараховано" : "не зараховано";
        }
        if (score >= 90) {
            return "відмінно";
        } else if (score >= 74) {
            return "добре";
        } else if (score >= PASS_SCORE) {
            return "задовільно";
        }
        return "незадовільно";
    }

    public static boolean passed(int score) {
        return score >= PASS_SCORE;
    }

    public static Date toDate(LocalDate date) {
        return date == null ? null : Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
