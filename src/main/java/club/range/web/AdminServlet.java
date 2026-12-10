package club.range.web;

import club.range.dao.ClubDao;
import club.range.dao.FeedbackDao;
import club.range.dao.FranchiseDao;
import club.range.dao.OrderDao;
import club.range.dao.RegistrationDao;
import club.range.dao.TournamentDao;
import club.range.dao.UserDao;
import club.range.model.Registration;
import club.range.model.Tournament;
import club.range.service.ChipService;
import club.range.service.ServiceException;
import club.range.service.TournamentService;
import club.range.util.Dates;
import club.range.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Панель администратора (доступ проверяет AuthFilter):
 * сводка, управление турнирами и результатами, игроками, заявками.
 */
@WebServlet("/admin/*")
public class AdminServlet extends BaseServlet {

    private static final Set<String> FORMATS = Set.of("FREEZEOUT", "KNOCKOUT", "DEEPSTACK", "TURBO");

    private final UserDao users = new UserDao();
    private final OrderDao orders = new OrderDao();
    private final TournamentDao tournaments = new TournamentDao();
    private final RegistrationDao registrations = new RegistrationDao();
    private final ClubDao clubs = new ClubDao();
    private final FranchiseDao franchise = new FranchiseDao();
    private final FeedbackDao feedback = new FeedbackDao();
    private final TournamentService tournamentService = new TournamentService();
    private final ChipService chipService = new ChipService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        req.setAttribute("tab", path);
        req.setAttribute("newRequests", franchise.countNew());
        req.setAttribute("unreadFeedback", feedback.countUnread());
        switch (path) {
            case "/" -> {
                req.setAttribute("playersCount", users.countPlayers());
                req.setAttribute("revenue", club.range.util.Fmt.rub(orders.revenue()));
                req.setAttribute("ordersCount", orders.countPaid());
                req.setAttribute("openCount", tournaments.countByStatus("OPEN"));
                req.setAttribute("finishedCount", tournaments.countByStatus("FINISHED"));
                req.setAttribute("orders", orders.listRecent(10));
                req.setAttribute("upcoming", tournaments.listUpcoming(null, 5));
                render(req, resp, "admin/dashboard", "Панель администратора");
            }
            case "/tournaments" -> {
                req.setAttribute("tournaments", tournaments.listAll());
                req.setAttribute("clubs", clubs.listAll());
                render(req, resp, "admin/tournaments", "Турниры — администрирование");
            }
            case "/tournament" -> {
                Optional<Tournament> t = tournaments.findById(intParam(req, "id", 0));
                if (t.isEmpty()) { notFound(resp); return; }
                showTournament(req, resp, t.get());
            }
            case "/users" -> {
                req.setAttribute("q", param(req, "q"));
                req.setAttribute("users", users.search(param(req, "q")));
                render(req, resp, "admin/users", "Игроки — администрирование");
            }
            case "/requests" -> {
                req.setAttribute("requests", franchise.listAll());
                req.setAttribute("messages", feedback.listAll());
                render(req, resp, "admin/requests", "Заявки и сообщения");
            }
            default -> notFound(resp);
        }
    }

    private void showTournament(HttpServletRequest req, HttpServletResponse resp, Tournament t)
            throws ServletException, IOException {
        req.setAttribute("tab", "/tournaments");
        req.setAttribute("t", t);
        req.setAttribute("players", registrations.listByTournament(t.getId()));
        req.setAttribute("clubs", clubs.listAll());
        render(req, resp, "admin/tournament", t.getTitle());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        int id = intParam(req, "id", 0);
        try {
            switch (path) {
                case "/tournaments/create" -> {
                    Tournament t = readTournament(req, new Tournament());
                    if (t == null) { redirect(req, resp, "/admin/tournaments"); return; }
                    int newId = tournaments.create(t);
                    flash(req, "success", "Турнир «" + t.getTitle() + "» создан и открыт для регистрации");
                    redirect(req, resp, "/admin/tournament?id=" + newId);
                }
                case "/tournament/update" -> {
                    Tournament t = tournamentService.get(id);
                    if (t.isOpen() && readTournament(req, t) != null) {
                        if (t.getMaxPlayers() < t.getRegisteredCount())
                            throw new ServiceException("Мест не может быть меньше, чем уже зарегистрировано игроков");
                        tournaments.update(t);
                        flash(req, "success", "Изменения сохранены");
                    }
                    redirect(req, resp, "/admin/tournament?id=" + id);
                }
                case "/tournament/finish" -> {
                    Map<Integer, Integer> places = new HashMap<>();
                    Map<Integer, Integer> kos = new HashMap<>();
                    for (Registration r : registrations.listByTournament(id)) {
                        places.put(r.getId(), intParam(req, "place_" + r.getId(), 0));
                        kos.put(r.getId(), intParam(req, "ko_" + r.getId(), 0));
                    }
                    tournamentService.finish(id, places, kos);
                    flash(req, "success", "Итоги подведены, очки рейтинга начислены игрокам");
                    redirect(req, resp, "/admin/tournament?id=" + id);
                }
                case "/tournament/cancel" -> {
                    tournamentService.cancel(id);
                    flash(req, "info", "Турнир отменён, взносы возвращены участникам");
                    redirect(req, resp, "/admin/tournament?id=" + id);
                }
                case "/users/chips" -> {
                    chipService.adjust(id, intParam(req, "delta", 0), param(req, "comment"));
                    flash(req, "success", "Баланс игрока изменён");
                    redirect(req, resp, "/admin/users?q=" + java.net.URLEncoder.encode(param(req, "q"), "UTF-8"));
                }
                case "/users/role" -> {
                    if (id == me(req).getId()) throw new ServiceException("Нельзя изменить собственную роль");
                    users.setRole(id, "ADMIN".equals(param(req, "role")) ? "ADMIN" : "PLAYER");
                    flash(req, "success", "Роль пользователя изменена");
                    redirect(req, resp, "/admin/users");
                }
                case "/requests/status" -> {
                    String status = param(req, "status");
                    if (Set.of("NEW", "IN_WORK", "DONE").contains(status)) franchise.setStatus(id, status);
                    redirect(req, resp, "/admin/requests");
                }
                case "/feedback/read" -> {
                    feedback.markRead(id);
                    redirect(req, resp, "/admin/requests#messages");
                }
                default -> notFound(resp);
            }
        } catch (ServiceException e) {
            flash(req, "error", e.getMessage());
            String back = path.startsWith("/tournament/") ? "/admin/tournament?id=" + id
                    : path.startsWith("/users") ? "/admin/users" : "/admin";
            redirect(req, resp, back);
        }
    }

    /** Чтение и проверка полей формы турнира. При ошибке — flash-сообщение и null. */
    private Tournament readTournament(HttpServletRequest req, Tournament t) {
        String title = param(req, "title");
        String format = param(req, "format");
        String start = param(req, "startAt");
        int buyIn = intParam(req, "buyIn", -1);
        int stack = intParam(req, "startingStack", 0);
        int max = intParam(req, "maxPlayers", 0);
        int clubId = intParam(req, "clubId", 0);
        Validator v = new Validator()
                .required("title", title, "Укажите название турнира").maxLength("title", title, 80)
                .check(FORMATS.contains(format), "format", "Выберите формат")
                .check(buyIn >= 0 && buyIn <= 100_000, "buyIn", "Взнос: от 0 до 100 000 фишек")
                .check(stack >= 1000, "startingStack", "Стартовый стек: от 1 000")
                .check(max >= 2 && max <= 500, "maxPlayers", "Количество мест: от 2 до 500");
        String startDb = null;
        try {
            startDb = Dates.toDb(Dates.parse(start));
        } catch (Exception e) {
            v.error("startAt", "Укажите дату и время начала");
        }
        if (!v.ok()) {
            flash(req, "error", String.join(". ", v.getErrors().values()));
            return null;
        }
        t.setTitle(title);
        t.setFormat(format);
        t.setStartAt(startDb);
        t.setBuyIn(buyIn);
        t.setStartingStack(stack);
        t.setMaxPlayers(max);
        t.setClubId(clubId > 0 ? clubId : null);
        t.setDescription(param(req, "description"));
        return t;
    }
}
