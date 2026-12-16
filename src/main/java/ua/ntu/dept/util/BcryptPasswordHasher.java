package ua.ntu.dept.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Безпечне зберігання паролів: BCrypt з випадковою сіллю та фактором вартості 10.
 */
public class BcryptPasswordHasher implements PasswordHasher {

    private static final int LOG_ROUNDS = 10;

    @Override
    public String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(LOG_ROUNDS));
    }

    @Override
    public boolean verify(String plainPassword, String hash) {
        if (plainPassword == null || hash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hash);
        } catch (IllegalArgumentException e) {
            // некоректний формат хешу в БД
            return false;
        }
    }
}
