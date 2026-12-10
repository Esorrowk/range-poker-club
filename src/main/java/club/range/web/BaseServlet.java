package club.range.web;

import club.range.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Общие методы для всех сервлетов сайта. */
public abstract class BaseServlet extends HttpServlet {

    /** Текущий пользователь или null. */
    protected User me(HttpServletRequest req) {
        return (User) req.getAttribute("me");
    }

    /** Отображение JSP-страницы из /WEB-INF/views. */
    protected void render(HttpServletRequest req, HttpServletResponse resp, String view, String title)
            throws ServletException, IOException {
        req.setAttribute("title", title);
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /** Сообщение, которое будет показано на следующей странице. type: success | error | info */
    protected void flash(HttpServletRequest req, String type, String message) {
        req.getSession().setAttribute("flash", Map.of("type", type, "text", message));
    }

    protected String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    protected int intParam(HttpServletRequest req, String name, int def) {
        try {
            return Integer.parseInt(param(req, name).replaceAll("[\\s ]", ""));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    /** Требует вход: если пользователь не авторизован — перенаправляет на /login и возвращает null. */
    protected User requireUser(HttpServletRequest req, HttpServletResponse resp, String back) throws IOException {
        User me = me(req);
        if (me == null) {
            flash(req, "info", "Войдите или зарегистрируйтесь, чтобы продолжить");
            redirect(req, resp, "/login?next=" + URLEncoder.encode(back, StandardCharsets.UTF_8));
        }
        return me;
    }

    protected void notFound(HttpServletResponse resp) throws IOException {
        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    /** Безопасный адрес возврата: только внутренние пути сайта (защита от open redirect). */
    protected static String safeNext(String next, String def) {
        if (next == null || !next.startsWith("/") || next.startsWith("//") || next.contains("\\")) return def;
        return next;
    }
}
