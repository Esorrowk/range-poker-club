package club.range.service;

import club.range.dao.RegistrationDao;
import club.range.dao.TransactionDao;
import club.range.dao.UserDao;
import club.range.model.PlayerStats;
import club.range.model.Registration;
import club.range.model.User;
import club.range.util.Dates;

import java.util.List;

/** Расчёт игровой статистики для личного кабинета и публичного профиля. */
public class StatsService {

    private static final int BASE_RATING = 1000;

    private final RegistrationDao registrations = new RegistrationDao();
    private final UserDao users = new UserDao();
    private final TransactionDao transactions = new TransactionDao();

    public PlayerStats forUser(User user) {
        List<Registration> results = registrations.listResults(user.getId());
        PlayerStats s = new PlayerStats();
        s.setTournaments(results.size());

        int placeSum = 0, best = 0, rating = BASE_RATING;
        s.getRatingHistory().add(BASE_RATING);
        s.getRatingLabels().add("Старт");
        for (Registration r : results) {
            int place = r.getPlace();
            placeSum += place;
            if (best == 0 || place < best) best = place;
            if (place == 1) s.setWins(s.getWins() + 1);
            if (place <= 3) s.setPodiums(s.getPodiums() + 1);
            if (place <= 9) s.setFinalTables(s.getFinalTables() + 1);
            s.setKnockouts(s.getKnockouts() + r.getKnockouts());
            s.setTotalPoints(s.getTotalPoints() + r.getPoints());
            rating += r.getPoints();
            s.getRatingHistory().add(rating);
            s.getRatingLabels().add(Dates.date(r.getTournamentStart()) + " · " + r.getTournamentTitle()
                    + " · " + place + "-е место");
        }
        s.setAvgPlace(results.isEmpty() ? 0 : (double) placeSum / results.size());
        s.setBestPlace(best);
        s.setChipsSpent(transactions.spentOnBuyIns(user.getId()));
        s.setRatingPosition(user.isAdmin() ? 0 : users.ratingPosition(user.getId()));
        s.setTotalPlayers(users.countPlayers());
        s.setUpcoming(registrations.listUpcoming(user.getId()).size());
        return s;
    }
}
