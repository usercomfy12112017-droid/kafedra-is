package ua.ntu.dept.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Накопичувач помилок валідації з набором типових перевірок.
 */
final class Check {

    static final Pattern PERSON_NAME = Pattern.compile("^[\\p{L}][\\p{L}'’ .\\-]{3,119}$");
    static final Pattern LOGIN = Pattern.compile("^[A-Za-z0-9._\\-]{3,50}$");
    static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    static final Pattern CODE = Pattern.compile("^[\\p{L}\\p{N}\\-]{3,20}$");

    private final Map<String, String> errors = new LinkedHashMap<>();

    Check required(String field, String value, String label) {
        if (value == null || value.isBlank()) {
            errors.putIfAbsent(field, "Поле «" + label + "» є обов’язковим");
        }
        return this;
    }

    Check maxLength(String field, String value, int max, String label) {
        if (value != null && value.length() > max) {
            errors.putIfAbsent(field, "Поле «" + label + "» не може бути довшим за " + max + " символів");
        }
        return this;
    }

    Check matches(String field, String value, Pattern pattern, String message) {
        if (value != null && !value.isBlank() && !pattern.matcher(value).matches()) {
            errors.putIfAbsent(field, message);
        }
        return this;
    }

    Check range(String field, int value, int min, int max, String label) {
        if (value < min || value > max) {
            errors.putIfAbsent(field, "Значення поля «" + label + "» має бути від " + min + " до " + max);
        }
        return this;
    }

    Check isTrue(String field, boolean condition, String message) {
        if (!condition) {
            errors.putIfAbsent(field, message);
        }
        return this;
    }

    Check password(String field, String value) {
        boolean ok = value != null && value.length() >= 8 && value.length() <= 72
                && value.chars().anyMatch(Character::isLetter)
                && value.chars().anyMatch(Character::isDigit);
        if (!ok) {
            errors.putIfAbsent(field, "Пароль має містити 8–72 символи, щонайменше одну літеру та одну цифру");
        }
        return this;
    }

    Check add(String field, String message) {
        errors.putIfAbsent(field, message);
        return this;
    }

    boolean hasErrors() {
        return !errors.isEmpty();
    }

    /** Кидає {@link ValidationException}, якщо є хоча б одна помилка. */
    void throwIfAny() {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
