package club.range.dao;

import club.range.db.Jdbc;
import club.range.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Доступ к таблице users. */
public class UserDao {

    private static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setEmail(rs.getString("email"));
        u.setNickname(rs.getString("nickname"));
        u.setFullName(rs.getString("full_name"));
        u.setPhone(rs.getString("phone"));
        u.setCity(rs.getString("city"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(rs.getString("role"));
        u.setChipBalance(rs.getInt("chip_balance"));
        u.setRating(rs.getInt("rating"));
        u.setCreatedAt(rs.getString("created_at"));
        return u;
    }

    public Optional<User> findById(int id) {
        return Jdbc.queryOne("SELECT * FROM users WHERE id = ?", UserDao::map, id);
    }

    public Optional<User> findByEmail(String email) {
        return Jdbc.queryOne("SELECT * FROM users WHERE lower(email) = lower(?)", UserDao::map, email);
    }

    public boolean emailExists(String email) {
        return Jdbc.queryInt("SELECT COUNT(*) FROM users WHERE lower(email) = lower(?)", email) > 0;
    }

    public boolean nicknameExists(String nickname, int exceptId) {
        return Jdbc.queryInt("SELECT COUNT(*) FROM users WHERE lower(nickname) = lower(?) AND id <> ?",
                nickname, exceptId) > 0;
    }

    public int create(User u) {
        return Jdbc.insert("""
                INSERT INTO users (email, nickname, full_name, phone, city, password_hash, role, chip_balance, rating)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                u.getEmail(), u.getNickname(), u.getFullName(), u.getPhone(), u.getCity(),
                u.getPasswordHash(), u.getRole(), u.getChipBalance(), u.getRating());
    }

    public void updateProfile(User u) {
        Jdbc.update("UPDATE users SET nickname = ?, full_name = ?, phone = ?, city = ? WHERE id = ?",
                u.getNickname(), u.getFullName(), u.getPhone(), u.getCity(), u.getId());
    }

    public void updatePassword(int userId, String hash) {
        Jdbc.update("UPDATE users SET password_hash = ? WHERE id = ?", hash, userId);
    }

    /**
     * Изменяет баланс фишек. Списание не выполнится, если фишек недостаточно.
     * @return true, если баланс изменён
     */
    public boolean changeBalance(int userId, int delta) {
        return Jdbc.update("UPDATE users SET chip_balance = chip_balance + ? WHERE id = ? AND chip_balance + ? >= 0",
                delta, userId, delta) == 1;
    }

    public void addRating(int userId, int points) {
        Jdbc.update("UPDATE users SET rating = rating + ? WHERE id = ?", points, userId);
    }

    public void setRole(int userId, String role) {
        Jdbc.update("UPDATE users SET role = ? WHERE id = ?", role, userId);
    }

    public List<User> search(String q) {
        String like = "%" + (q == null ? "" : q.trim().toLowerCase()) + "%";
        return Jdbc.query("""
                SELECT * FROM users
                WHERE lower(nickname) LIKE ? OR lower(email) LIKE ? OR lower(full_name) LIKE ?
                ORDER BY created_at DESC""", UserDao::map, like, like, like);
    }

    /** Таблица рейтинга игроков (администраторы не участвуют). */
    public List<User> leaderboard(int limit) {
        return Jdbc.query("SELECT * FROM users WHERE role = 'PLAYER' ORDER BY rating DESC, nickname LIMIT ?",
                UserDao::map, limit);
    }

    public int countPlayers() {
        return Jdbc.queryInt("SELECT COUNT(*) FROM users WHERE role = 'PLAYER'");
    }

    /** Позиция игрока в общем рейтинге (1 — лучший). */
    public int ratingPosition(int userId) {
        return Jdbc.queryInt("""
                SELECT COUNT(*) + 1 FROM users
                WHERE role = 'PLAYER' AND rating > (SELECT rating FROM users WHERE id = ?)""", userId);
    }
}
