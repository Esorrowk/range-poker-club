package club.range.web;

import club.range.dao.OrderDao;
import club.range.dao.PackageDao;
import club.range.model.ChipPackage;
import club.range.model.Order;
import club.range.model.User;
import club.range.service.ChipService;
import club.range.service.ServiceException;
import club.range.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/**
 * Покупка фишек: /chips — витрина пакетов, /chips/checkout?package= — оформление,
 * /chips/success?order= — подтверждение оплаты.
 */
@WebServlet("/chips/*")
public class ChipsServlet extends BaseServlet {

    private final PackageDao packages = new PackageDao();
    private final OrderDao orders = new OrderDao();
    private final ChipService chips = new ChipService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        switch (path) {
            case "/" -> {
                req.setAttribute("packages", packages.listActive());
                render(req, resp, "chips", "Клубные фишки");
            }
            case "/checkout" -> {
                int pid = intParam(req, "package", 0);
                User me = requireUser(req, resp, "/chips/checkout?package=" + pid);
                if (me == null) return;
                Optional<ChipPackage> p = packages.findActive(pid);
                if (p.isEmpty()) { notFound(resp); return; }
                req.setAttribute("pkg", p.get());
                req.setAttribute("balanceAfter", club.range.util.Fmt.num(me.getChipBalance() + p.get().getTotalChips()));
                render(req, resp, "checkout", "Оформление заказа");
            }
            case "/success" -> {
                User me = requireUser(req, resp, "/cabinet/wallet");
                if (me == null) return;
                Optional<Order> o = orders.findForUser(intParam(req, "order", 0), me.getId());
                if (o.isEmpty()) { notFound(resp); return; }
                req.setAttribute("order", o.get());
                render(req, resp, "success", "Оплата прошла успешно");
            }
            default -> notFound(resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"/checkout".equals(req.getPathInfo())) { notFound(resp); return; }
        int pid = intParam(req, "package", 0);
        User me = requireUser(req, resp, "/chips/checkout?package=" + pid);
        if (me == null) return;
        Optional<ChipPackage> p = packages.findActive(pid);
        if (p.isEmpty()) { notFound(resp); return; }

        String method = "SBP".equals(param(req, "method")) ? "SBP" : "CARD";
        String card = param(req, "card").replaceAll("\\D", "");
        Validator v = new Validator();
        if ("CARD".equals(method)) {
            v.check(card.length() >= 16 && card.length() <= 19 && Validator.luhn(card), "card", "Проверьте номер карты");
            v.check(Validator.validExpiry(param(req, "expiry")), "expiry", "Срок действия в формате ММ/ГГ");
            v.check(param(req, "cvc").matches("^\\d{3}$"), "cvc", "3 цифры на обороте карты");
            v.required("holder", param(req, "holder"), "Укажите имя владельца");
        }
        v.check(req.getParameter("agree") != null, "agree", "Необходимо согласие с условиями");

        if (v.ok()) {
            try {
                int orderId = chips.purchase(me.getId(), pid, method, card);
                redirect(req, resp, "/chips/success?order=" + orderId);
                return;
            } catch (ServiceException e) {
                v.error("form", e.getMessage());
            }
        }
        req.setAttribute("pkg", p.get());
        req.setAttribute("balanceAfter", club.range.util.Fmt.num(me.getChipBalance() + p.get().getTotalChips()));
        req.setAttribute("errors", v.getErrors());
        req.setAttribute("method", method);
        render(req, resp, "checkout", "Оформление заказа");
    }
}
