package club.range.web;

import club.range.dao.ClubDao;
import club.range.dao.PackageDao;
import club.range.dao.RegistrationDao;
import club.range.dao.TournamentDao;
import club.range.dao.UserDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Главная страница. */
@WebServlet("")
public class HomeServlet extends BaseServlet {

    private final TournamentDao tournaments = new TournamentDao();
    private final PackageDao packages = new PackageDao();
    private final UserDao users = new UserDao();
    private final ClubDao clubs = new ClubDao();
    private final RegistrationDao registrations = new RegistrationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("upcoming", tournaments.listUpcoming(null, 3));
        req.setAttribute("packages", packages.listActive());
        req.setAttribute("leaders", users.leaderboard(5));
        req.setAttribute("playersCount", users.countPlayers());
        req.setAttribute("finishedCount", tournaments.countByStatus("FINISHED"));
        req.setAttribute("citiesCount", clubs.countCities());
        req.setAttribute("gamesCount", registrations.totalGamesPlayed());
        render(req, resp, "home", "Спортивный покер в Санкт-Петербурге");
    }
}
