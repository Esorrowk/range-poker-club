package club.range.web;

import club.range.dao.OrderDao;
import club.range.dao.RegistrationDao;
import club.range.dao.TransactionDao;
import club.range.dao.UserDao;
import club.range.model.Registration;
import club.range.model.User;
import club.range.service.AuthService;
import club.range.service.ServiceException;
import club.range.service.StatsService;
import club.range.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * Личный кабинет игрока (доступ проверяет AuthFilter):
 * /cabinet — статистика, /cabinet/wallet — фишки и заказы, /cabinet/settings — профиль.
 */
@WebServlet("/cabinet/*")
public class CabinetServlet extends BaseServlet {

    private final StatsService stats = new StatsService();
    private final RegistrationDao registrations = new RegistrationDao();
    private final OrderDao orders = new OrderDao();
    private final TransactionDao transactions = new TransactionDao();
    private final UserDao users = new UserDao();
    private final AuthService auth = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User me = me(req);
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        req.setAttribute("tab", path);
        switch (path) {
            case "/" -> {
                req.setAttribute("stats", stats.forUser(me));
                List<Registration> results = registrations.listResults(me.getId());
                Collections.reverse(results);
                req.setAttribute("results", results);
                req.setAttribute("upcoming", registrations.listUpcoming(me.getId()));
                render(req, resp, "cabinet/stats", "Личный кабинет");
            }
            case "/wallet" -> {
                req.setAttribute("orders", orders.listByUser(me.getId()));
                req.setAttribute("transactions", transactions.listByUser(me.getId(), 50));
                render(req, resp, "cabinet/wallet", "Мои фишки");
            }
            case "/settings" -> render(req, resp, "cabinet/settings", "Настройки профиля");
            default -> notFound(resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User me = me(req);
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        req.setAttribute("tab", "/settings");
        if (path.equals("/settings")) {
            String nickname = param(req, "nickname");
            Validator v = new Validator()
                    .required("fullName", param(req, "fullName"), "Укажите имя и фамилию")
                    .maxLength("fullName", param(req, "fullName"), 60)
                    .required("nickname", nickname, "Укажите никнейм").nickname("nickname", nickname)
                    .required("phone", param(req, "phone"), "Укажите телефон").phone("phone", param(req, "phone"))
                    .maxLength("city", param(req, "city"), 40);
            if (v.ok() && users.nicknameExists(nickname, me.getId())) v.error("nickname", "Этот никнейм уже занят");
            if (v.ok()) {
                me.setFullName(param(req, "fullName"));
                me.setNickname(nickname);
                me.setPhone(param(req, "phone"));
                me.setCity(param(req, "city").isEmpty() ? null : param(req, "city"));
                users.updateProfile(me);
                flash(req, "success", "Профиль сохранён");
                redirect(req, resp, "/cabinet/settings");
                return;
            }
            req.setAttribute("errors", v.getErrors());
            render(req, resp, "cabinet/settings", "Настройки профиля");
        } else if (path.equals("/password")) {
            String next = req.getParameter("newPassword");
            Validator v = new Validator()
                    .required("current", req.getParameter("current"), "Введите текущий пароль")
                    .password("newPassword", next)
                    .check(next != null && next.equals(req.getParameter("newPassword2")), "newPassword2", "Пароли не совпадают");
            if (v.ok()) {
                try {
                    auth.changePassword(me, req.getParameter("current"), next);
                    flash(req, "success", "Пароль изменён");
                    redirect(req, resp, "/cabinet/settings");
                    return;
                } catch (ServiceException e) {
                    v.error("current", e.getMessage());
                }
            }
            req.setAttribute("pwErrors", v.getErrors());
            render(req, resp, "cabinet/settings", "Настройки профиля");
        } else {
            notFound(resp);
        }
    }
}
