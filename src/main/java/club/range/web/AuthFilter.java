package club.range.web;

import club.range.model.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Разграничение доступа: /cabinet/* — только для вошедших пользователей,
 * /admin/* — только для администраторов.
 */
public class AuthFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        User me = (User) req.getAttribute("me");
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (me == null) {
            String next = URLEncoder.encode(path, StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/login?next=" + next);
            return;
        }
        if (path.startsWith("/admin") && !me.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Раздел доступен только администраторам клуба");
            return;
        }
        chain.doFilter(req, resp);
    }
}
