package club.range.web;

import club.range.dao.RegistrationDao;
import club.range.dao.UserDao;
import club.range.model.User;
import club.range.service.StatsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/** Рейтинг игроков (/rating) и публичный профиль игрока (/player?id=). */
@WebServlet({"/rating", "/player"})
public class RatingServlet extends BaseServlet {

    private final UserDao users = new UserDao();
    private final RegistrationDao registrations = new RegistrationDao();
    private final StatsService stats = new StatsService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/player".equals(req.getServletPath())) {
            Optional<User> p = users.findById(intParam(req, "id", 0)).filter(u -> !u.isAdmin());
            if (p.isEmpty()) { notFound(resp); return; }
            req.setAttribute("player", p.get());
            req.setAttribute("stats", stats.forUser(p.get()));
            var results = registrations.listResults(p.get().getId());
            java.util.Collections.reverse(results);
            req.setAttribute("results", results);
            render(req, resp, "player", p.get().getNickname());
            return;
        }
        req.setAttribute("leaders", users.leaderboard(100));
        render(req, resp, "rating", "Рейтинг игроков");
    }
}
