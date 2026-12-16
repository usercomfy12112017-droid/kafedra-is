package ua.ntu.dept.service;

import java.util.Optional;

import ua.ntu.dept.dao.UserDao;
import ua.ntu.dept.model.User;
import ua.ntu.dept.util.PasswordHasher;

/**
 * Автентифікація користувачів і зміна пароля.
 */
public class AuthService {

    static final String BAD_CREDENTIALS = "Невірний логін або пароль";

    private final UserDao userDao;
    private final PasswordHasher hasher;
    /** Хеш-«пустушка» для вирівнювання часу відповіді, коли логін не існує. */
    private final String dummyHash;

    public AuthService(UserDao userDao, PasswordHasher hasher) {
        this.userDao = userDao;
        this.hasher = hasher;
        this.dummyHash = hasher.hash("dummy-password-for-timing");
    }

    /**
     * Перевіряє логін і пароль.
     *
     * @return користувач для збереження в сесії (без хешу пароля)
     * @throws ValidationException якщо поля порожні
     * @throws AuthException       якщо облікові дані невірні або запис вимкнено
     */
    public User authenticate(String login, String password) {
        Check check = new Check()
                .required("login", login, "Логін")
                .required("password", password, "Пароль");
        check.throwIfAny();

        Optional<User> found = userDao.findByLogin(login.trim());
        String hash = found.map(User::getPasswordHash).orElse(dummyHash);
        boolean passwordOk = hasher.verify(password, hash);
        if (found.isEmpty() || !passwordOk) {
            throw new AuthException(BAD_CREDENTIALS);
        }
        User user = found.get();
        if (!user.isEnabled()) {
            throw new AuthException("Обліковий запис вимкнено. Зверніться до адміністратора");
        }
        return user.toSessionUser();
    }

    /** Зміна власного пароля. */
    public void changePassword(User sessionUser, String oldPassword, String newPassword, String repeat) {
        User stored = userDao.findById(sessionUser.getId())
                .orElseThrow(() -> new NotFoundException("Користувача не знайдено"));
        Check check = new Check()
                .required("oldPassword", oldPassword, "Поточний пароль")
                .password("newPassword", newPassword);
        if (!check.hasErrors() && !hasher.verify(oldPassword, stored.getPasswordHash())) {
            check.add("oldPassword", "Поточний пароль введено невірно");
        }
        if (newPassword != null && !newPassword.equals(repeat)) {
            check.add("repeat", "Паролі не збігаються");
        }
        check.throwIfAny();
        userDao.updatePassword(stored.getId(), hasher.hash(newPassword));
    }
}
