package club.range.dao;

import club.range.db.Jdbc;
import club.range.model.Tournament;
import club.range.util.Dates;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Доступ к таблице tournaments. */
public class TournamentDao {

    /** Турнир + клуб + количество зарегистрированных игроков (подзапрос). */
    private static final String SELECT = """
            SELECT t.*, c.city AS club_city, c.address AS club_address,
                   (SELECT COUNT(*) FROM registrations r WHERE r.tournament_id = t.id) AS registered
            FROM tournaments t
            LEFT JOIN clubs c ON c.id = t.club_id
            """;

    private static Tournament map(ResultSet rs) throws SQLException {
        Tournament t = new Tournament();
        t.setId(rs.getInt("id"));
        t.setTitle(rs.getString("title"));
        t.setFormat(rs.getString("format"));
        t.setStartAt(rs.getString("start_at"));
        t.setPriceRub(rs.getInt("price_rub"));
        t.setStartingStack(rs.getInt("starting_stack"));
        t.setMaxPlayers(rs.getInt("max_players"));
        int clubId = rs.getInt("club_id");
        t.setClubId(rs.wasNull() ? null : clubId);
        t.setClubCity(rs.getString("club_city"));
        t.setClubAddress(rs.getString("club_address"));
        t.setStatus(rs.getString("status"));
        t.setDescription(rs.getString("description"));
        t.setRegisteredCount(rs.getInt("registered"));
        return t;
    }

    public Optional<Tournament> findById(int id) {
        return Jdbc.queryOne(SELECT + " WHERE t.id = ?", TournamentDao::map, id);
    }

    /** Предстоящие турниры, с фильтром по формату (null — все). */
    public List<Tournament> listUpcoming(String format, int limit) {
        if (format == null || format.isBlank()) {
            return Jdbc.query(SELECT + " WHERE t.status = 'OPEN' AND t.start_at > ? ORDER BY t.start_at LIMIT ?",
                    TournamentDao::map, Dates.now(), limit);
        }
        return Jdbc.query(SELECT + " WHERE t.status = 'OPEN' AND t.start_at > ? AND t.format = ? ORDER BY t.start_at LIMIT ?",
                TournamentDao::map, Dates.now(), format, limit);
    }

    public List<Tournament> listFinished(int limit) {
        return Jdbc.query(SELECT + " WHERE t.status = 'FINISHED' ORDER BY t.start_at DESC LIMIT ?",
                TournamentDao::map, limit);
    }

    public List<Tournament> listAll() {
        return Jdbc.query(SELECT + " ORDER BY CASE t.status WHEN 'OPEN' THEN 0 ELSE 1 END, t.start_at DESC",
                TournamentDao::map);
    }

    public int create(Tournament t) {
        return Jdbc.insert("""
                INSERT INTO tournaments (title, format, start_at, price_rub, starting_stack, max_players, club_id, status, description)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                t.getTitle(), t.getFormat(), t.getStartAt(), t.getPriceRub(), t.getStartingStack(),
                t.getMaxPlayers(), t.getClubId(), t.getStatus(), t.getDescription());
    }

    public void update(Tournament t) {
        Jdbc.update("""
                UPDATE tournaments SET title = ?, format = ?, start_at = ?, price_rub = ?, starting_stack = ?,
                       max_players = ?, club_id = ?, description = ? WHERE id = ?""",
                t.getTitle(), t.getFormat(), t.getStartAt(), t.getPriceRub(), t.getStartingStack(),
                t.getMaxPlayers(), t.getClubId(), t.getDescription(), t.getId());
    }

    public void setStatus(int id, String status) {
        Jdbc.update("UPDATE tournaments SET status = ? WHERE id = ?", status, id);
    }

    public int countByStatus(String status) {
        return Jdbc.queryInt("SELECT COUNT(*) FROM tournaments WHERE status = ?", status);
    }
}
