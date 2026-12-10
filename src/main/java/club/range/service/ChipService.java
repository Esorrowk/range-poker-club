package club.range.service;

import club.range.dao.OrderDao;
import club.range.dao.PackageDao;
import club.range.dao.TransactionDao;
import club.range.dao.UserDao;
import club.range.db.Database;
import club.range.model.ChipPackage;
import club.range.model.Order;

/**
 * Покупка клубных фишек.
 * <p>
 * Оплата работает в учебном демо-режиме: реальное списание денег не выполняется,
 * номер карты проверяется (алгоритм Луна) и не сохраняется — в БД пишутся только последние 4 цифры.
 */
public class ChipService {

    private final PackageDao packages = new PackageDao();
    private final OrderDao orders = new OrderDao();
    private final UserDao users = new UserDao();
    private final TransactionDao transactions = new TransactionDao();

    /**
     * Оформляет заказ в одной транзакции: заказ + пополнение баланса + запись в журнал.
     * @return номер созданного заказа
     */
    public int purchase(int userId, int packageId, String method, String cardDigits) {
        ChipPackage p = packages.findActive(packageId)
                .orElseThrow(() -> new ServiceException("Пакет фишек не найден"));
        return Database.inTransaction(() -> {
            Order o = new Order();
            o.setUserId(userId);
            o.setPackageId(p.getId());
            o.setChips(p.getTotalChips());
            o.setAmountRub(p.getPriceRub());
            o.setPaymentMethod(method);
            o.setCardLast4("CARD".equals(method) ? cardDigits.substring(cardDigits.length() - 4) : null);
            int orderId = orders.create(o);
            users.changeBalance(userId, p.getTotalChips());
            transactions.add(userId, p.getTotalChips(), "PURCHASE",
                    "Пакет «" + p.getName() + "», заказ " + String.format("R-%06d", orderId));
            return orderId;
        });
    }

    /** Ручная корректировка баланса администратором. */
    public void adjust(int userId, int delta, String comment) {
        if (delta == 0) throw new ServiceException("Укажите ненулевое количество фишек");
        Database.inTransaction(() -> {
            if (!users.changeBalance(userId, delta))
                throw new ServiceException("Баланс игрока не может стать отрицательным");
            transactions.add(userId, delta, "ADMIN",
                    comment == null || comment.isBlank() ? "Корректировка администратором" : comment.trim());
            return null;
        });
    }
}
