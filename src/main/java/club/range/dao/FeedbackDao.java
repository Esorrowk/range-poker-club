package club.range.dao;

import club.range.db.Jdbc;
import club.range.model.Feedback;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Доступ к таблице feedback. */
public class FeedbackDao {

    private static Feedback map(ResultSet rs) throws SQLException {
        Feedback f = new Feedback();
        f.setId(rs.getInt("id"));
        f.setName(rs.getString("name"));
        f.setEmail(rs.getString("email"));
        f.setTopic(rs.getString("topic"));
        f.setMessage(rs.getString("message"));
        f.setRead(rs.getInt("is_read") == 1);
        f.setCreatedAt(rs.getString("created_at"));
        return f;
    }

    public int create(Feedback f) {
        return Jdbc.insert("INSERT INTO feedback (name, email, topic, message) VALUES (?, ?, ?, ?)",
                f.getName(), f.getEmail(), f.getTopic(), f.getMessage());
    }

    public List<Feedback> listAll() {
        return Jdbc.query("SELECT * FROM feedback ORDER BY is_read, created_at DESC", FeedbackDao::map);
    }

    public void markRead(int id) {
        Jdbc.update("UPDATE feedback SET is_read = 1 WHERE id = ?", id);
    }

    public int countUnread() {
        return Jdbc.queryInt("SELECT COUNT(*) FROM feedback WHERE is_read = 0");
    }
}
