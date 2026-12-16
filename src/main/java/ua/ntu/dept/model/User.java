package ua.ntu.dept.model;

/**
 * Обліковий запис користувача системи. Для ролей TEACHER і STUDENT поле profileId містить ідентифікатор
 * запису викладача або студента.
 */
public class User implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String login;
    private String passwordHash;
    private Role role;
    private boolean enabled;
    private Long profileId;
    private String displayName;

    public User() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Long getProfileId() {
        return profileId;
    }

    public void setProfileId(Long profileId) {
        this.profileId = profileId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isTeacher() {
        return role == Role.TEACHER;
    }

    public boolean isStudent() {
        return role == Role.STUDENT;
    }

    /** Копія без хешу пароля, яка зберігається в HTTP-сесії. */
    public User toSessionUser() {
        User u = new User();
        u.id = id;
        u.login = login;
        u.role = role;
        u.enabled = enabled;
        u.profileId = profileId;
        u.displayName = displayName;
        return u;
    }
}
