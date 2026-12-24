package club.range.service;

import club.range.dao.RegistrationDao;
import club.range.dao.TicketDao;
import club.range.dao.TournamentDao;
import club.range.db.Database;
import club.range.model.Ticket;
import club.range.model.Tournament;

/**
 * Продажа билетов на турниры.
 * <p>
 * Оплата работает в учебном демо-режиме: реальное списание денег не выполняется,
 * номер карты проверяется (алгоритм Луна) и не сохраняется — в БД пишутся только последние 4 цифры.
 */
public class TicketService {

    private final TicketDao tickets = new TicketDao();
    private final TournamentDao tournaments = new TournamentDao();
    private final RegistrationDao registrations = new RegistrationDao();

    /**
     * Покупка билета в одной транзакции: проверка мест + билет + запись в список участников.
     * @param shownPrice цена, которую игрок видел на странице оплаты
     * @return id созданного билета
     */
    public int buy(int userId, int tournamentId, int shownPrice, String method, String cardDigits) {
        return Database.inTransaction(() -> {
            Tournament t = tournaments.findById(tournamentId)
                    .orElseThrow(() -> new ServiceException("Турнир не найден"));
            if (!t.isOpen() || t.isStarted()) throw new ServiceException("Продажа билетов на этот турнир закрыта");
            if (registrations.exists(tournamentId, userId)) throw new ServiceException("У вас уже есть билет на этот турнир");
            if (t.isFull()) throw new ServiceException("Все билеты на турнир проданы");
            if (t.getPriceRub() != shownPrice)
                throw new ServiceException("Цена билета изменилась: теперь " + t.getPriceText() + ". Проверьте заказ и повторите оплату");

            Ticket k = new Ticket();
            k.setUserId(userId);
            k.setTournamentId(tournamentId);
            k.setAmountRub(t.getPriceRub());
            k.setPaymentMethod(t.isFree() ? "FREE" : method);
            k.setCardLast4("CARD".equals(k.getPaymentMethod()) ? cardDigits.substring(cardDigits.length() - 4) : null);
            int id = tickets.create(k);
            registrations.create(tournamentId, userId);
            return id;
        });
    }

    /** Возврат билета до начала турнира: место освобождается, оплата возвращается. */
    public void refund(int userId, int tournamentId) {
        Database.inTransaction(() -> {
            Ticket k = tickets.findPaid(tournamentId, userId)
                    .orElseThrow(() -> new ServiceException("У вас нет билета на этот турнир"));
            if (!k.isRefundable()) throw new ServiceException("Вернуть билет можно только до начала турнира");
            tickets.refund(k.getId());
            registrations.delete(tournamentId, userId);
            return null;
        });
    }
}
