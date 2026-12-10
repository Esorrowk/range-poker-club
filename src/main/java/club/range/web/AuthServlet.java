package club.range.web;

import club.range.model.User;
import club.range.service.AuthService;
import club.range.service.ServiceException;
import club.range.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;

/** Регистрация, вход и выход. */
@WebServlet({"/login", "/register", "/logout"})
public class AuthServlet extends BaseServlet {

    private final AuthService auth = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/logout" -> redirect(req, resp, "/");
            case "/register" -> {
                if (me(req) != null) { redirect(req, resp, "/cabinet"); return; }
                render(req, resp, "register", "Регистрация");
            }
            default -> {
                if (me(req) != null) { redirect(req, resp, "/cabinet"); return; }
                req.setAttribute("next", safeNext(req.getParameter("next"), ""));
                render(req, resp, "login", "Вход");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/logout" -> {
                req.getSession().invalidate();
                req.getSession(true);
                flash(req, "info", "Вы вышли из аккаунта. До встречи за столом!");
                redirect(req, resp, "/");
            }
            case "/register" -> register(req, resp);
            default -> login(req, resp);
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = param(req, "email");
        String next = safeNext(req.getParameter("next"), "");
        Optional<User> user = auth.login(email, req.getParameter("password"));
        if (user.isEmpty()) {
            req.setAttribute("error", "Неверный e-mail или пароль");
            req.setAttribute("email", email);
            req.setAttribute("next", next);
            render(req, resp, "login", "Вход");
            return;
        }
        startSession(req, user.get());
        flash(req, "success", "С возвращением, " + user.get().getNickname() + "!");
        redirect(req, resp, next.isEmpty() ? (user.get().isAdmin() ? "/admin" : "/cabinet") : next);
    }

    private void register(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = param(req, "email");
        String nickname = param(req, "nickname");
        String fullName = param(req, "fullName");
        String phone = param(req, "phone");
        String city = param(req, "city");
        String password = req.getParameter("password");

        Validator v = new Validator()
                .required("fullName", fullName, "Укажите имя и фамилию").maxLength("fullName", fullName, 60)
                .required("nickname", nickname, "Придумайте никнейм").nickname("nickname", nickname)
                .required("email", email, "Укажите e-mail").email("email", email).maxLength("email", email, 80)
                .required("phone", phone, "Укажите телефон").phone("phone", phone)
                .maxLength("city", city, 40)
                .password("password", password)
                .check(password != null && password.equals(req.getParameter("password2")), "password2", "Пароли не совпадают")
                .check(req.getParameter("adult") != null, "adult", "Регистрация доступна только с 18 лет");

        if (v.ok()) {
            try {
                User u = auth.register(email, nickname, fullName, phone, city, password);
                startSession(req, u);
                flash(req, "success", "Добро пожаловать в RANGE! На ваш баланс начислено "
                        + AuthService.WELCOME_BONUS + " приветственных фишек.");
                redirect(req, resp, "/cabinet");
                return;
            } catch (ServiceException e) {
                v.error(e.getMessage().contains("e-mail") ? "email" : "nickname", e.getMessage());
            }
        }
        req.setAttribute("errors", v.getErrors());
        req.setAttribute("form", req.getParameterMap());
        render(req, resp, "register", "Регистрация");
    }

    /** Новая сессия после входа — защита от фиксации сессии. */
    private void startSession(HttpServletRequest req, User u) {
        req.getSession().invalidate();
        HttpSession s = req.getSession(true);
        s.setAttribute(AppFilter.USER_ID, u.getId());
        s.setMaxInactiveInterval(60 * 60 * 8);
    }
}
