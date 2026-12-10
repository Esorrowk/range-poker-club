package club.range.dao;

import club.range.db.Jdbc;
import club.range.model.Order;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Доступ к таблице orders. */
public class OrderDao {

    private static final String SELECT = """
            SELECT o.*, p.name AS package_name, u.nickname AS user_nickname
            FROM orders o
            JOIN chip_packages p ON p.id = o.package_id
            JOIN users u ON u.id = o.user_id
            """;

    private static Order map(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setUserId(rs.getInt("user_id"));
        o.setUserNickname(rs.getString("user_nickname"));
        o.setPackageId(rs.getInt("package_id"));
        o.setPackageName(rs.getString("package_name"));
        o.setChips(rs.getInt("chips"));
        o.setAmountRub(rs.getInt("amount_rub"));
        o.setPaymentMethod(rs.getString("payment_method"));
        o.setCardLast4(rs.getString("card_last4"));
        o.setStatus(rs.getString("status"));
        o.setCreatedAt(rs.getString("created_at"));
        return o;
    }

    public int create(Order o) {
        return Jdbc.insert("""
                INSERT INTO orders (user_id, package_id, chips, amount_rub, payment_method, card_last4, status)
                VALUES (?, ?, ?, ?, ?, ?, 'PAID')""",
                o.getUserId(), o.getPackageId(), o.getChips(), o.getAmountRub(),
                o.getPaymentMethod(), o.getCardLast4());
    }

    public Optional<Order> findForUser(int id, int userId) {
        return Jdbc.queryOne(SELECT + " WHERE o.id = ? AND o.user_id = ?", OrderDao::map, id, userId);
    }

    public List<Order> listByUser(int userId) {
        return Jdbc.query(SELECT + " WHERE o.user_id = ? ORDER BY o.created_at DESC, o.id DESC", OrderDao::map, userId);
    }

    public List<Order> listRecent(int limit) {
        return Jdbc.query(SELECT + " ORDER BY o.created_at DESC, o.id DESC LIMIT ?", OrderDao::map, limit);
    }

    public long revenue() {
        return Jdbc.queryLong("SELECT COALESCE(SUM(amount_rub), 0) FROM orders WHERE status = 'PAID'");
    }

    public int countPaid() {
        return Jdbc.queryInt("SELECT COUNT(*) FROM orders WHERE status = 'PAID'");
    }
}
