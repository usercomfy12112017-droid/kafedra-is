package ua.ntu.dept.model;

/**
 * Ролі користувачів системи.
 */
public enum Role {
    ADMIN("Адміністратор"),
    TEACHER("Викладач"),
    STUDENT("Студент");

    private final String title;

    Role(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
