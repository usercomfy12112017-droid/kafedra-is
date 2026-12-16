package ua.ntu.dept.service;

/**
 * Користувач намагається отримати доступ до чужих даних (відповідь HTTP 403).
 */
public class ForbiddenException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ForbiddenException(String message) {
        super(message);
    }
}
