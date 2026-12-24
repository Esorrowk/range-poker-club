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
                INSERT INTO users (email, nickname, full_name, phone, city, password_hash, role, rating)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
                u.getEmail(), u.getNickname(), u.getFullName(), u.getPhone(), u.getCity(),
                u.getPasswordHash(), u.getRole(), u.getRating());
    }

    public void updateProfile(User u) {
        Jdbc.update("UPDATE users SET nickname = ?, full_name = ?, phone = ?, city = ? WHERE id = ?",
                u.getNickname(), u.getFullName(), u.getPhone(), u.getCity(), u.getId());
    }

    public void updatePassword(int userId, String hash) {
        Jdbc.update("UPDATE users SET password_hash = ? WHERE id = ?", hash, userId);
    }

    public void addRating(int userId, int points) {
        Jdbc.update("UPDATE users SET rating = rating + ? WHERE id = ?", points, userId);
    }

    public void setRole(int userId, String role) {
        Jdbc.update("UPDATE users SET role = ? WHERE id = ?", role, userId);
    }

    /** Поиск игроков для админ-панели: вместе с количеством билетов и суммой оплат. */
    public List<User> search(String q) {
        String like = "%" + (q == null ? "" : q.trim().toLowerCase()) + "%";
        return Jdbc.query("""
                SELECT u.*, COUNT(k.id) AS ticket_count, COALESCE(SUM(k.amount_rub), 0) AS spent_rub
                FROM users u LEFT JOIN tickets k ON k.user_id = u.id AND k.status = 'PAID'
                WHERE lower(u.nickname) LIKE ? OR lower(u.email) LIKE ? OR lower(u.full_name) LIKE ?
                GROUP BY u.id
                ORDER BY u.created_at DESC""", rs -> {
            User u = map(rs);
            u.setTicketCount(rs.getInt("ticket_count"));
            u.setSpentRub(rs.getInt("spent_rub"));
            return u;
        }, like, like, like);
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
