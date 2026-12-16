package ua.ntu.dept.service;

/**
 * Невдала автентифікація (невірний логін або пароль, вимкнений обліковий запис).
 */
public class AuthException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public AuthException(String message) {
        super(message);
    }
}
