package club.range.dao;

import club.range.db.Jdbc;
import club.range.model.Ticket;
import club.range.util.Dates;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Доступ к таблице tickets (билеты на турниры). */
public class TicketDao {

    private static final String SELECT = """
            SELECT k.*, u.nickname AS user_nickname, t.title, t.format, t.start_at,
                   t.status AS tournament_status, c.city AS club_city, c.address AS club_address
            FROM tickets k
            JOIN tournaments t ON t.id = k.tournament_id
            JOIN users u ON u.id = k.user_id
            LEFT JOIN clubs c ON c.id = t.club_id
            """;

    private static Ticket map(ResultSet rs) throws SQLException {
        Ticket k = new Ticket();
        k.setId(rs.getInt("id"));
        k.setUserId(rs.getInt("user_id"));
        k.setUserNickname(rs.getString("user_nickname"));
        k.setTournamentId(rs.getInt("tournament_id"));
        k.setAmountRub(rs.getInt("amount_rub"));
        k.setPaymentMethod(rs.getString("payment_method"));
        k.setCardLast4(rs.getString("card_last4"));
        k.setStatus(rs.getString("status"));
        k.setCreatedAt(rs.getString("created_at"));
        k.setRefundedAt(rs.getString("refunded_at"));
        k.setTournamentTitle(rs.getString("title"));
        k.setTournamentFormat(rs.getString("format"));
        k.setTournamentStart(rs.getString("start_at"));
        k.setTournamentStatus(rs.getString("tournament_status"));
        k.setClubCity(rs.getString("club_city"));
        k.setClubAddress(rs.getString("club_address"));
        return k;
    }

    /** Новый оплаченный билет. Если дата покупки не задана, используется текущее время. */
    public int create(Ticket k) {
        return Jdbc.insert("""
                INSERT INTO tickets (user_id, tournament_id, amount_rub, payment_method, card_last4, status, created_at)
                VALUES (?, ?, ?, ?, ?, 'PAID', ?)""",
                k.getUserId(), k.getTournamentId(), k.getAmountRub(), k.getPaymentMethod(), k.getCardLast4(),
                k.getCreatedAt() == null ? Dates.now() : k.getCreatedAt());
    }

    public Optional<Ticket> findForUser(int id, int userId) {
        return Jdbc.queryOne(SELECT + " WHERE k.id = ? AND k.user_id = ?", TicketDao::map, id, userId);
    }

    /** Оплаченный билет игрока на турнир. */
    public Optional<Ticket> findPaid(int tournamentId, int userId) {
        return Jdbc.queryOne(SELECT + " WHERE k.tournament_id = ? AND k.user_id = ? AND k.status = 'PAID'",
                TicketDao::map, tournamentId, userId);
    }

    /** Билеты игрока: сначала действующие (ближайший турнир первым), затем остальные от новых к старым. */
    public List<Ticket> listByUser(int userId) {
        return Jdbc.query(SELECT + """
                 WHERE k.user_id = ?
                 ORDER BY CASE WHEN k.status = 'PAID' AND t.status = 'OPEN' THEN t.start_at ELSE '9999' END,
                          t.start_at DESC, k.id DESC""", TicketDao::map, userId);
    }

    public List<Ticket> listRecent(int limit) {
        return Jdbc.query(SELECT + " ORDER BY k.created_at DESC, k.id DESC LIMIT ?", TicketDao::map, limit);
    }

    public void refund(int id) {
        Jdbc.update("UPDATE tickets SET status = 'REFUNDED', refunded_at = ? WHERE id = ? AND status = 'PAID'",
                Dates.now(), id);
    }

    /** Возврат всех билетов отменённого турнира. */
    public int refundAll(int tournamentId) {
        return Jdbc.update("UPDATE tickets SET status = 'REFUNDED', refunded_at = ? WHERE tournament_id = ? AND status = 'PAID'",
                Dates.now(), tournamentId);
    }

    /** Количество действующих билетов игрока на предстоящие турниры. */
    public int countActive(int userId) {
        return Jdbc.queryInt("""
                SELECT COUNT(*) FROM tickets k JOIN tournaments t ON t.id = k.tournament_id
                WHERE k.user_id = ? AND k.status = 'PAID' AND t.status = 'OPEN'""", userId);
    }

    public int countPaid() {
        return Jdbc.queryInt("SELECT COUNT(*) FROM tickets WHERE status = 'PAID'");
    }

    public long revenue() {
        return Jdbc.queryLong("SELECT COALESCE(SUM(amount_rub), 0) FROM tickets WHERE status = 'PAID'");
    }

    public long revenueByTournament(int tournamentId) {
        return Jdbc.queryLong("SELECT COALESCE(SUM(amount_rub), 0) FROM tickets WHERE status = 'PAID' AND tournament_id = ?",
                tournamentId);
    }
}
