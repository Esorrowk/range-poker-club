package club.range.service;

import club.range.dao.RegistrationDao;
import club.range.dao.TournamentDao;
import club.range.dao.TransactionDao;
import club.range.dao.UserDao;
import club.range.db.Database;
import club.range.model.Registration;
import club.range.model.Tournament;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Турниры: регистрация игроков, отмена участия, подведение итогов и начисление рейтинга.
 */
public class TournamentService {

    private final TournamentDao tournaments = new TournamentDao();
    private final RegistrationDao registrations = new RegistrationDao();
    private final UserDao users = new UserDao();
    private final TransactionDao transactions = new TransactionDao();

    /**
     * Очки рейтинга RANGE за турнир.
     * <ul>
     *   <li>за место: 10 очков за каждого игрока, которого участник «пересидел», + 10 за участие;</li>
     *   <li>бонус призёрам: 1-е место +100, 2-е +60, 3-е +30;</li>
     *   <li>за каждый нокаут: +5 (в формате Knockout +15).</li>
     * </ul>
     */
    public static int calcPoints(int place, int fieldSize, int knockouts, String format) {
        int points = (fieldSize - place + 1) * 10;
        if (place == 1) points += 100;
        else if (place == 2) points += 60;
        else if (place == 3) points += 30;
        points += knockouts * ("KNOCKOUT".equals(format) ? 15 : 5);
        return points;
    }

    public Tournament get(int id) {
        return tournaments.findById(id).orElseThrow(() -> new ServiceException("Турнир не найден"));
    }

    /** Регистрация на турнир со списанием взноса в фишках. */
    public void register(int userId, int tournamentId) {
        Database.inTransaction(() -> {
            Tournament t = get(tournamentId);
            if (!t.isOpen()) throw new ServiceException("Регистрация на этот турнир закрыта");
            if (registrations.exists(tournamentId, userId)) throw new ServiceException("Вы уже зарегистрированы");
            if (registrations.count(tournamentId) >= t.getMaxPlayers())
                throw new ServiceException("Все места на турнир заняты");
            if (t.getBuyIn() > 0 && !users.changeBalance(userId, -t.getBuyIn()))
                throw new ServiceException("Недостаточно фишек. Пополните баланс в разделе «Фишки»");
            registrations.create(tournamentId, userId);
            if (t.getBuyIn() > 0)
                transactions.add(userId, -t.getBuyIn(), "BUYIN", "Взнос: " + t.getTitle());
            return null;
        });
    }

    /** Отмена регистрации с возвратом фишек (до начала турнира). */
    public void unregister(int userId, int tournamentId) {
        Database.inTransaction(() -> {
            Tournament t = get(tournamentId);
            if (!t.isOpen()) throw new ServiceException("Турнир уже завершён — отмена невозможна");
            if (!registrations.delete(tournamentId, userId))
                throw new ServiceException("Вы не зарегистрированы на этот турнир");
            if (t.getBuyIn() > 0) {
                users.changeBalance(userId, t.getBuyIn());
                transactions.add(userId, t.getBuyIn(), "REFUND", "Возврат взноса: " + t.getTitle());
            }
            return null;
        });
    }

    /**
     * Подведение итогов турнира администратором.
     * @param places    id регистрации → занятое место
     * @param knockouts id регистрации → количество нокаутов
     */
    public void finish(int tournamentId, Map<Integer, Integer> places, Map<Integer, Integer> knockouts) {
        Database.inTransaction(() -> {
            Tournament t = get(tournamentId);
            if (!t.isOpen()) throw new ServiceException("Итоги этого турнира уже подведены");
            List<Registration> regs = registrations.listByTournament(tournamentId);
            int n = regs.size();
            if (n < 2) throw new ServiceException("Для подведения итогов нужно минимум 2 участника");

            Set<Integer> used = new HashSet<>();
            int totalKo = 0;
            for (Registration r : regs) {
                Integer place = places.get(r.getId());
                if (place == null || place < 1 || place > n)
                    throw new ServiceException("Укажите место от 1 до " + n + " для игрока " + r.getNickname());
                if (!used.add(place))
                    throw new ServiceException("Место " + place + " указано несколько раз");
                int ko = knockouts.getOrDefault(r.getId(), 0);
                if (ko < 0) throw new ServiceException("Количество нокаутов не может быть отрицательным");
                totalKo += ko;
            }
            if (totalKo > n - 1)
                throw new ServiceException("Нокаутов всего не может быть больше " + (n - 1));

            for (Registration r : regs) {
                int place = places.get(r.getId());
                int ko = knockouts.getOrDefault(r.getId(), 0);
                int points = calcPoints(place, n, ko, t.getFormat());
                registrations.setResult(r.getId(), place, ko, points);
                users.addRating(r.getUserId(), points);
            }
            tournaments.setStatus(tournamentId, "FINISHED");
            return null;
        });
    }

    /** Отмена турнира: всем участникам возвращаются взносы. */
    public void cancel(int tournamentId) {
        Database.inTransaction(() -> {
            Tournament t = get(tournamentId);
            if (!t.isOpen()) throw new ServiceException("Можно отменить только открытый турнир");
            for (Registration r : registrations.listByTournament(tournamentId)) {
                if (t.getBuyIn() > 0) {
                    users.changeBalance(r.getUserId(), t.getBuyIn());
                    transactions.add(r.getUserId(), t.getBuyIn(), "REFUND", "Турнир отменён: " + t.getTitle());
                }
            }
            tournaments.setStatus(tournamentId, "CANCELLED");
            return null;
        });
    }
}
