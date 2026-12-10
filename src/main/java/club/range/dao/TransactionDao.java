package club.range.dao;

import club.range.db.Jdbc;
import club.range.model.ChipTransaction;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Доступ к журналу chip_transactions. */
public class TransactionDao {

    private static ChipTransaction map(ResultSet rs) throws SQLException {
        ChipTransaction t = new ChipTransaction();
        t.setId(rs.getInt("id"));
        t.setUserId(rs.getInt("user_id"));
        t.setAmount(rs.getInt("amount"));
        t.setType(rs.getString("type"));
        t.setDescription(rs.getString("description"));
        t.setCreatedAt(rs.getString("created_at"));
        return t;
    }

    public void add(int userId, int amount, String type, String description) {
        Jdbc.insert("INSERT INTO chip_transactions (user_id, amount, type, description) VALUES (?, ?, ?, ?)",
                userId, amount, type, description);
    }

    public void addAt(int userId, int amount, String type, String description, String createdAt) {
        Jdbc.insert("INSERT INTO chip_transactions (user_id, amount, type, description, created_at) VALUES (?, ?, ?, ?, ?)",
                userId, amount, type, description, createdAt);
    }

    public List<ChipTransaction> listByUser(int userId, int limit) {
        return Jdbc.query("SELECT * FROM chip_transactions WHERE user_id = ? ORDER BY created_at DESC, id DESC LIMIT ?",
                TransactionDao::map, userId, limit);
    }

    public int spentOnBuyIns(int userId) {
        return -Jdbc.queryInt("SELECT COALESCE(SUM(amount), 0) FROM chip_transactions WHERE user_id = ? AND type IN ('BUYIN', 'REFUND')",
                userId);
    }
}
