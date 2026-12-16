package ua.ntu.dept.util;

import ua.ntu.dept.model.Role;

/**
 * Правила розмежування доступу за префіксом URL.
 * <ul>
 *   <li>/admin/*   – адміністратор;</li>
 *   <li>/teacher/* – викладач;</li>
 *   <li>/student/* – студент;</li>
 *   <li>/staff/*   – адміністратор і викладач;</li>
 *   <li>решта захищених адрес (/home, /profile/*) – будь-який авторизований користувач.</li>
 * </ul>
 */
public final class AccessPolicy {

    private AccessPolicy() {
    }

    /** Адреси, доступні без входу в систему. */
    public static boolean isPublic(String path) {
        return path.equals("/login")
                || path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.equals("/favicon.ico");
    }

    public static boolean isAllowed(String path, Role role) {
        if (role == null) {
            return false;
        }
        if (path.startsWith("/admin/") || path.equals("/admin")) {
            return role == Role.ADMIN;
        }
        if (path.startsWith("/teacher/") || path.equals("/teacher")) {
            return role == Role.TEACHER;
        }
        if (path.startsWith("/student/") || path.equals("/student")) {
            return role == Role.STUDENT;
        }
        if (path.startsWith("/staff/") || path.equals("/staff")) {
            return role == Role.ADMIN || role == Role.TEACHER;
        }
        return true;
    }

    /** Початкова сторінка користувача залежно від ролі. */
    public static String homePath(Role role) {
        switch (role) {
            case ADMIN:
                return "/admin/students";
            case TEACHER:
                return "/teacher/grades";
            default:
                return "/student/grades";
        }
    }
}
