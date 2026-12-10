package club.range.web;

import club.range.dao.RegistrationDao;
import club.range.dao.TournamentDao;
import club.range.model.Tournament;
import club.range.model.User;
import club.range.service.ServiceException;
import club.range.service.TournamentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

/**
 * Турниры: /tournaments — расписание, /tournaments/view?id= — карточка турнира,
 * POST /tournaments/register и /tournaments/unregister — запись и отмена.
 */
@WebServlet("/tournaments/*")
public class TournamentServlet extends BaseServlet {

    private static final Set<String> FORMATS = Set.of("FREEZEOUT", "KNOCKOUT", "DEEPSTACK", "TURBO");
    private final TournamentDao tournaments = new TournamentDao();
    private final RegistrationDao registrations = new RegistrationDao();
    private final TournamentService service = new TournamentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        if (path.equals("/view")) {
            view(req, resp);
        } else if (path.equals("/")) {
            String format = param(req, "format");
            if (!FORMATS.contains(format)) format = "";
            req.setAttribute("format", format);
            req.setAttribute("tournaments", tournaments.listUpcoming(format, 100));
            req.setAttribute("finished", tournaments.listFinished(6));
            render(req, resp, "tournaments", "Расписание турниров");
        } else {
            notFound(resp);
        }
    }

    private void view(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Optional<Tournament> t = tournaments.findById(intParam(req, "id", 0));
        if (t.isEmpty()) { notFound(resp); return; }
        User me = me(req);
        req.setAttribute("t", t.get());
        req.setAttribute("players", registrations.listByTournament(t.get().getId()));
        req.setAttribute("registered", me != null && registrations.exists(t.get().getId(), me.getId()));
        render(req, resp, "tournament", t.get().getTitle());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = intParam(req, "id", 0);
        String back = "/tournaments/view?id=" + id;
        User me = requireUser(req, resp, back);
        if (me == null) return;
        try {
            switch (req.getPathInfo() == null ? "" : req.getPathInfo()) {
                case "/register" -> {
                    service.register(me.getId(), id);
                    flash(req, "success", "Вы зарегистрированы на турнир. Взнос списан с баланса фишек. Удачи за столом!");
                }
                case "/unregister" -> {
                    service.unregister(me.getId(), id);
                    flash(req, "info", "Регистрация отменена, фишки возвращены на баланс");
                }
                default -> { notFound(resp); return; }
            }
        } catch (ServiceException e) {
            flash(req, "error", e.getMessage());
        }
        redirect(req, resp, safeNext(req.getParameter("back"), back));
    }
}
