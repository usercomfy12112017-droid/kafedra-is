package ua.ntu.dept.util;

/**
 * Хешування та перевірка паролів. Інтерфейс дає змогу підміняти алгоритм у тестах.
 */
public interface PasswordHasher {

    String hash(String plainPassword);

    boolean verify(String plainPassword, String hash);
}
