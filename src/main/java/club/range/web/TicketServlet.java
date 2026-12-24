package club.range.web;

import club.range.dao.RegistrationDao;
import club.range.dao.TicketDao;
import club.range.dao.TournamentDao;
import club.range.model.Ticket;
import club.range.model.Tournament;
import club.range.model.User;
import club.range.service.ServiceException;
import club.range.service.TicketService;
import club.range.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/**
 * Билеты на турниры: /tickets/checkout?tournament= — оформление и оплата,
 * /tickets/success?ticket= — купленный билет, POST /tickets/refund — возврат.
 */
@WebServlet("/tickets/*")
public class TicketServlet extends BaseServlet {

    private final TournamentDao tournaments = new TournamentDao();
    private final RegistrationDao registrations = new RegistrationDao();
    private final TicketDao tickets = new TicketDao();
    private final TicketService service = new TicketService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        switch (path) {
            case "/" -> redirect(req, resp, "/tournaments");
            case "/checkout" -> {
                int tid = intParam(req, "tournament", 0);
                User me = requireUser(req, resp, "/tickets/checkout?tournament=" + tid);
                if (me == null) return;
                Optional<Tournament> t = tournaments.findById(tid);
                if (t.isEmpty()) { notFound(resp); return; }
                if (registrations.exists(tid, me.getId()) || !t.get().isOnSale()) {
                    flash(req, "info", t.get().isOnSale() ? "У вас уже есть билет на этот турнир"
                            : "Продажа билетов на этот турнир закрыта");
                    redirect(req, resp, "/tournaments/view?id=" + tid);
                    return;
                }
                req.setAttribute("t", t.get());
                render(req, resp, "checkout", "Покупка билета");
            }
            case "/success" -> {
                User me = requireUser(req, resp, "/cabinet/tickets");
                if (me == null) return;
                Optional<Ticket> k = tickets.findForUser(intParam(req, "ticket", 0), me.getId());
                if (k.isEmpty()) { notFound(resp); return; }
                req.setAttribute("tk", k.get());
                render(req, resp, "success", "Билет куплен");
            }
            default -> notFound(resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getPathInfo() == null ? "" : req.getPathInfo()) {
            case "/checkout" -> checkout(req, resp);
            case "/refund" -> refund(req, resp);
            default -> notFound(resp);
        }
    }

    private void checkout(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int tid = intParam(req, "tournament", 0);
        User me = requireUser(req, resp, "/tickets/checkout?tournament=" + tid);
        if (me == null) return;
        Optional<Tournament> t = tournaments.findById(tid);
        if (t.isEmpty()) { notFound(resp); return; }

        String method = "SBP".equals(param(req, "method")) ? "SBP" : "CARD";
        String card = param(req, "card").replaceAll("\\D", "");
        Validator v = new Validator();
        if (!t.get().isFree() && "CARD".equals(method)) {
            v.check(card.length() >= 16 && card.length() <= 19 && Validator.luhn(card), "card", "Проверьте номер карты");
            v.check(Validator.validExpiry(param(req, "expiry")), "expiry", "Срок действия в формате ММ/ГГ");
            v.check(param(req, "cvc").matches("^\\d{3}$"), "cvc", "3 цифры на обороте карты");
            v.required("holder", param(req, "holder"), "Укажите имя владельца");
        }
        v.check(req.getParameter("agree") != null, "agree", "Необходимо согласие с условиями");

        if (v.ok()) {
            try {
                int ticketId = service.buy(me.getId(), tid, intParam(req, "price", -1), method, card);
                redirect(req, resp, "/tickets/success?ticket=" + ticketId);
                return;
            } catch (ServiceException e) {
                v.error("form", e.getMessage());
            }
        }
        req.setAttribute("t", t.get());
        req.setAttribute("errors", v.getErrors());
        req.setAttribute("method", method);
        render(req, resp, "checkout", "Покупка билета");
    }

    private void refund(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int tid = intParam(req, "tournament", 0);
        String back = "/tournaments/view?id=" + tid;
        User me = requireUser(req, resp, back);
        if (me == null) return;
        try {
            service.refund(me.getId(), tid);
            flash(req, "info", "Билет возвращён, место освобождено. Деньги вернутся тем же способом оплаты (демо-режим)");
        } catch (ServiceException e) {
            flash(req, "error", e.getMessage());
        }
        redirect(req, resp, safeNext(req.getParameter("back"), back));
    }
}
