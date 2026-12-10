package club.range.service;

import club.range.dao.TransactionDao;
import club.range.dao.UserDao;
import club.range.db.Database;
import club.range.model.User;
import club.range.util.PasswordHasher;

import java.util.Optional;

/** Регистрация, вход и смена пароля. */
public class AuthService {

    /** Приветственный бонус новому игроку — хватает на первый турнир. */
    public static final int WELCOME_BONUS = 500;

    private final UserDao users = new UserDao();
    private final TransactionDao transactions = new TransactionDao();

    public User register(String email, String nickname, String fullName, String phone,
                         String city, String password) {
        return Database.inTransaction(() -> {
            if (users.emailExists(email)) throw new ServiceException("Этот e-mail уже зарегистрирован");
            if (users.nicknameExists(nickname, 0)) throw new ServiceException("Этот никнейм уже занят");
            User u = new User();
            u.setEmail(email.trim().toLowerCase());
            u.setNickname(nickname.trim());
            u.setFullName(fullName.trim());
            u.setPhone(phone == null ? null : phone.trim());
            u.setCity(city == null || city.isBlank() ? null : city.trim());
            u.setPasswordHash(PasswordHasher.hash(password));
            u.setChipBalance(WELCOME_BONUS);
            int id = users.create(u);
            transactions.add(id, WELCOME_BONUS, "BONUS", "Приветственный бонус RANGE");
            u.setId(id);
            return u;
        });
    }

    public Optional<User> login(String email, String password) {
        if (email == null || password == null) return Optional.empty();
        return users.findByEmail(email.trim())
                .filter(u -> PasswordHasher.verify(password, u.getPasswordHash()));
    }

    public void changePassword(User user, String current, String next) {
        User fresh = users.findById(user.getId()).orElseThrow(() -> new ServiceException("Пользователь не найден"));
        if (!PasswordHasher.verify(current, fresh.getPasswordHash()))
            throw new ServiceException("Текущий пароль указан неверно");
        users.updatePassword(user.getId(), PasswordHasher.hash(next));
    }
}
