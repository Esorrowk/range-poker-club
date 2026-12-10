package club.range.dao;

import club.range.db.Jdbc;
import club.range.model.Registration;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Доступ к таблице registrations (участие в турнирах и результаты). */
public class RegistrationDao {

    private static Registration mapPlayer(ResultSet rs) throws SQLException {
        Registration r = base(rs);
        r.setNickname(rs.getString("nickname"));
        r.setFullName(rs.getString("full_name"));
        r.setRating(rs.getInt("rating"));
        return r;
    }

    private static Registration mapHistory(ResultSet rs) throws SQLException {
        Registration r = base(rs);
        r.setTournamentTitle(rs.getString("title"));
        r.setTournamentFormat(rs.getString("format"));
        r.setTournamentStart(rs.getString("start_at"));
        r.setBuyIn(rs.getInt("buy_in"));
        r.setFieldSize(rs.getInt("field_size"));
        return r;
    }

    private static Registration base(ResultSet rs) throws SQLException {
        Registration r = new Registration();
        r.setId(rs.getInt("id"));
        r.setTournamentId(rs.getInt("tournament_id"));
        r.setUserId(rs.getInt("user_id"));
        r.setRegisteredAt(rs.getString("registered_at"));
        int place = rs.getInt("place");
        r.setPlace(rs.wasNull() ? null : place);
        r.setKnockouts(rs.getInt("knockouts"));
        r.setPoints(rs.getInt("points"));
        return r;
    }

    public boolean exists(int tournamentId, int userId) {
        return Jdbc.queryInt("SELECT COUNT(*) FROM registrations WHERE tournament_id = ? AND user_id = ?",
                tournamentId, userId) > 0;
    }

    public int count(int tournamentId) {
        return Jdbc.queryInt("SELECT COUNT(*) FROM registrations WHERE tournament_id = ?", tournamentId);
    }

    public void create(int tournamentId, int userId) {
        Jdbc.insert("INSERT INTO registrations (tournament_id, user_id) VALUES (?, ?)", tournamentId, userId);
    }

    public void createAt(int tournamentId, int userId, String registeredAt) {
        Jdbc.insert("INSERT INTO registrations (tournament_id, user_id, registered_at) VALUES (?, ?, ?)",
                tournamentId, userId, registeredAt);
    }

    public boolean delete(int tournamentId, int userId) {
        return Jdbc.update("DELETE FROM registrations WHERE tournament_id = ? AND user_id = ? AND place IS NULL",
                tournamentId, userId) == 1;
    }

    /** Участники турнира: сначала по занятому месту, затем по времени регистрации. */
    public List<Registration> listByTournament(int tournamentId) {
        return Jdbc.query("""
                SELECT r.*, u.nickname, u.full_name, u.rating
                FROM registrations r JOIN users u ON u.id = r.user_id
                WHERE r.tournament_id = ?
                ORDER BY r.place IS NULL, r.place, r.registered_at""", RegistrationDao::mapPlayer, tournamentId);
    }

    private static final String HISTORY = """
            SELECT r.*, t.title, t.format, t.start_at, t.buy_in,
                   (SELECT COUNT(*) FROM registrations x WHERE x.tournament_id = t.id) AS field_size
            FROM registrations r JOIN tournaments t ON t.id = r.tournament_id
            """;

    /** Сыгранные турниры игрока (в хронологическом порядке). */
    public List<Registration> listResults(int userId) {
        return Jdbc.query(HISTORY + " WHERE r.user_id = ? AND t.status = 'FINISHED' AND r.place IS NOT NULL ORDER BY t.start_at",
                RegistrationDao::mapHistory, userId);
    }

    /** Предстоящие турниры, на которые записан игрок. */
    public List<Registration> listUpcoming(int userId) {
        return Jdbc.query(HISTORY + " WHERE r.user_id = ? AND t.status = 'OPEN' ORDER BY t.start_at",
                RegistrationDao::mapHistory, userId);
    }

    public Optional<Registration> find(int id) {
        return Jdbc.queryOne("""
                SELECT r.*, u.nickname, u.full_name, u.rating
                FROM registrations r JOIN users u ON u.id = r.user_id WHERE r.id = ?""",
                RegistrationDao::mapPlayer, id);
    }

    public void setResult(int registrationId, int place, int knockouts, int points) {
        Jdbc.update("UPDATE registrations SET place = ?, knockouts = ?, points = ? WHERE id = ?",
                place, knockouts, points, registrationId);
    }

    public int totalGamesPlayed() {
        return Jdbc.queryInt("SELECT COUNT(*) FROM registrations WHERE place IS NOT NULL");
    }
}
