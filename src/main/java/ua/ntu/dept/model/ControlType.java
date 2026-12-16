package ua.ntu.dept.model;

/**
 * Форма підсумкового контролю з дисципліни.
 */
public enum ControlType {
    EXAM("Екзамен"),
    CREDIT("Залік");

    private final String title;

    ControlType(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
