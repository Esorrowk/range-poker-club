package club.range.web;

import club.range.dao.TicketDao;
import club.range.dao.TournamentDao;
import club.range.dao.UserDao;
import club.range.model.PlayerStats;
import club.range.model.Tournament;
import club.range.model.User;
import club.range.service.StatsService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * REST API (JSON, только чтение):
 * <ul>
 *   <li>GET /api/tournaments — ближайшие турниры;</li>
 *   <li>GET /api/leaderboard — топ-20 рейтинга;</li>
 *   <li>GET /api/me — профиль и статистика текущего игрока (нужен вход).</li>
 * </ul>
 * Используется скриптом app.js для обновления счётчика билетов без перезагрузки страницы.
 */
@WebServlet("/api/*")
public class ApiServlet extends BaseServlet {

    private final TournamentDao tournaments = new TournamentDao();
    private final UserDao users = new UserDao();
    private final TicketDao tickets = new TicketDao();
    private final StatsService stats = new StatsService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        StringBuilder json = new StringBuilder();
        switch (path) {
            case "/tournaments" -> {
                List<Tournament> list = tournaments.listUpcoming(null, 20);
                json.append('[');
                for (int i = 0; i < list.size(); i++) {
                    Tournament t = list.get(i);
                    if (i > 0) json.append(',');
                    json.append('{')
                            .append("\"id\":").append(t.getId()).append(',')
                            .append("\"title\":").append(str(t.getTitle())).append(',')
                            .append("\"format\":").append(str(t.getFormat())).append(',')
                            .append("\"startAt\":").append(str(t.getStartAt())).append(',')
                            .append("\"priceRub\":").append(t.getPriceRub()).append(',')
                            .append("\"registered\":").append(t.getRegisteredCount()).append(',')
                            .append("\"maxPlayers\":").append(t.getMaxPlayers()).append(',')
                            .append("\"spotsLeft\":").append(t.getSpotsLeft())
                            .append('}');
                }
                json.append(']');
            }
            case "/leaderboard" -> {
                List<User> list = users.leaderboard(20);
                json.append('[');
                for (int i = 0; i < list.size(); i++) {
                    User u = list.get(i);
                    if (i > 0) json.append(',');
                    json.append("{\"position\":").append(i + 1)
                            .append(",\"id\":").append(u.getId())
                            .append(",\"nickname\":").append(str(u.getNickname()))
                            .append(",\"city\":").append(str(u.getCity()))
                            .append(",\"rating\":").append(u.getRating()).append('}');
                }
                json.append(']');
            }
            case "/me" -> {
                User me = me(req);
                if (me == null) {
                    resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    json.append("{\"error\":\"unauthorized\"}");
                    break;
                }
                PlayerStats s = stats.forUser(me);
                json.append('{')
                        .append("\"id\":").append(me.getId())
                        .append(",\"nickname\":").append(str(me.getNickname()))
                        .append(",\"activeTickets\":").append(tickets.countActive(me.getId()))
                        .append(",\"rating\":").append(me.getRating())
                        .append(",\"ratingPosition\":").append(s.getRatingPosition())
                        .append(",\"tournaments\":").append(s.getTournaments())
                        .append(",\"wins\":").append(s.getWins())
                        .append(",\"podiums\":").append(s.getPodiums())
                        .append(",\"knockouts\":").append(s.getKnockouts())
                        .append('}');
            }
            default -> {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                json.append("{\"error\":\"not found\"}");
            }
        }
        resp.getWriter().write(json.toString());
    }

    /** Строка в JSON с экранированием спецсимволов. */
    private static String str(String s) {
        if (s == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '<' -> sb.append("\\u003c");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }
}
