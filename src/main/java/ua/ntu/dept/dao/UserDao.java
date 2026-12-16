package ua.ntu.dept.dao;

import java.util.Optional;

import ua.ntu.dept.model.User;

/**
 * Доступ до облікових записів.
 */
public interface UserDao {

    Optional<User> findByLogin(String login);

    Optional<User> findById(long id);

    void updatePassword(long userId, String passwordHash);

    long count();
}
