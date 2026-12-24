package club.range.web;

import club.range.dao.TicketDao;
import club.range.dao.UserDao;
import club.range.model.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Общий фильтр для всех запросов:
 * <ol>
 *   <li>кодировка UTF-8;</li>
 *   <li>загрузка текущего пользователя из сессии (атрибут «me»);</li>
 *   <li>защита от CSRF: каждая POST-форма должна содержать токен из сессии;</li>
 *   <li>перенос flash-сообщения из сессии в запрос (показывается один раз).</li>
 * </ol>
 */
public class AppFilter extends HttpFilter {

    public static final String USER_ID = "userId";
    public static final String CSRF = "csrf";
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UserDao users = new UserDao();
    private final TicketDao tickets = new TicketDao();

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (path.startsWith("/assets/") || path.equals("/favicon.ico")) {
            chain.doFilter(req, resp);
            return;
        }

        HttpSession session = req.getSession();
        Object uid = session.getAttribute(USER_ID);
        if (uid instanceof Integer id) {
            User me = users.findById(id).orElse(null);
            if (me == null) session.removeAttribute(USER_ID);
            else {
                req.setAttribute("me", me);
                req.setAttribute("ticketCount", tickets.countActive(id));
            }
        }

        String token = (String) session.getAttribute(CSRF);
        if (token == null) {
            byte[] b = new byte[24];
            RANDOM.nextBytes(b);
            token = HexFormat.of().formatHex(b);
            session.setAttribute(CSRF, token);
        }
        req.setAttribute(CSRF, token);

        if ("POST".equalsIgnoreCase(req.getMethod()) && !path.startsWith("/api/")
                && !token.equals(req.getParameter("_csrf"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Сессия устарела. Обновите страницу и повторите действие.");
            return;
        }

        Object flash = session.getAttribute("flash");
        if (flash != null) {
            req.setAttribute("flash", flash);
            session.removeAttribute("flash");
        }
        req.setAttribute("path", path);
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");
        chain.doFilter(req, resp);
    }
}
