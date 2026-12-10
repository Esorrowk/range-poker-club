package club.range.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Статистика игрока для личного кабинета.
 * Рассчитывается сервисом StatsService по завершённым турнирам.
 */
public class PlayerStats {
    private int tournaments;        // сыграно турниров
    private int wins;               // первых мест
    private int podiums;            // мест в топ-3
    private int finalTables;        // попаданий за финальный стол (топ-9)
    private double avgPlace;        // среднее место
    private int bestPlace;          // лучшее место
    private int knockouts;          // всего выбитых соперников
    private int totalPoints;        // набрано очков рейтинга
    private int chipsSpent;         // потрачено фишек на взносы
    private int ratingPosition;     // место в общем рейтинге
    private int totalPlayers;       // всего игроков в рейтинге
    private int upcoming;           // активных регистраций
    private final List<Integer> ratingHistory = new ArrayList<>();
    private final List<String> ratingLabels = new ArrayList<>();

    public int getWinRate() { return tournaments == 0 ? 0 : Math.round(wins * 100f / tournaments); }
    public int getPodiumRate() { return tournaments == 0 ? 0 : Math.round(podiums * 100f / tournaments); }
    public int getFinalTableRate() { return tournaments == 0 ? 0 : Math.round(finalTables * 100f / tournaments); }
    public String getAvgPlaceText() { return tournaments == 0 ? "—" : String.format("%.1f", avgPlace).replace('.', ','); }
    public String getBestPlaceText() { return bestPlace == 0 ? "—" : bestPlace + "-е"; }
    public double getAvgPointsValue() { return tournaments == 0 ? 0 : (double) totalPoints / tournaments; }
    public String getAvgPoints() { return tournaments == 0 ? "—" : String.valueOf(Math.round(getAvgPointsValue())); }
    public boolean isHasGames() { return tournaments > 0; }

    // ---------- данные для SVG-графика рейтинга (viewBox 0 0 600 220) ----------
    private static final int W = 600, H = 220, PAD = 24;

    private double x(int i) {
        int n = ratingHistory.size();
        return n <= 1 ? W / 2.0 : PAD + i * (W - 2.0 * PAD) / (n - 1);
    }

    private double y(int value) {
        int min = getChartMin(), max = getChartMax();
        return H - PAD - (value - min) * (H - 2.0 * PAD) / Math.max(1, max - min);
    }

    public int getChartMin() { return ratingHistory.stream().mapToInt(Integer::intValue).min().orElse(1000); }
    public int getChartMax() { return Math.max(getChartMin() + 1, ratingHistory.stream().mapToInt(Integer::intValue).max().orElse(1000)); }

    /** Точки ломаной: "x1,y1 x2,y2 ..." */
    public String getChartPoints() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ratingHistory.size(); i++) {
            sb.append(String.format(java.util.Locale.US, "%.1f,%.1f ", x(i), y(ratingHistory.get(i))));
        }
        return sb.toString().trim();
    }

    /** Замкнутый контур для заливки под графиком. */
    public String getChartArea() {
        if (ratingHistory.isEmpty()) return "";
        return String.format(java.util.Locale.US, "%.1f,%d %s %.1f,%d",
                x(0), H - PAD, getChartPoints(), x(ratingHistory.size() - 1), H - PAD);
    }

    /** Отдельные точки с подписями (для кружков и всплывающих подсказок). */
    public List<String[]> getChartDots() {
        List<String[]> dots = new ArrayList<>();
        for (int i = 0; i < ratingHistory.size(); i++) {
            dots.add(new String[]{
                    String.format(java.util.Locale.US, "%.1f", x(i)),
                    String.format(java.util.Locale.US, "%.1f", y(ratingHistory.get(i))),
                    String.valueOf(ratingHistory.get(i)),
                    ratingLabels.get(i)});
        }
        return dots;
    }

    public List<Integer> getRatingHistory() { return ratingHistory; }
    public List<String> getRatingLabels() { return ratingLabels; }

    public int getTournaments() { return tournaments; }
    public void setTournaments(int tournaments) { this.tournaments = tournaments; }
    public int getWins() { return wins; }
    public void setWins(int wins) { this.wins = wins; }
    public int getPodiums() { return podiums; }
    public void setPodiums(int podiums) { this.podiums = podiums; }
    public int getFinalTables() { return finalTables; }
    public void setFinalTables(int finalTables) { this.finalTables = finalTables; }
    public double getAvgPlace() { return avgPlace; }
    public void setAvgPlace(double avgPlace) { this.avgPlace = avgPlace; }
    public int getBestPlace() { return bestPlace; }
    public void setBestPlace(int bestPlace) { this.bestPlace = bestPlace; }
    public int getKnockouts() { return knockouts; }
    public void setKnockouts(int knockouts) { this.knockouts = knockouts; }
    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }
    public int getChipsSpent() { return chipsSpent; }
    public void setChipsSpent(int chipsSpent) { this.chipsSpent = chipsSpent; }
    public int getRatingPosition() { return ratingPosition; }
    public void setRatingPosition(int ratingPosition) { this.ratingPosition = ratingPosition; }
    public int getTotalPlayers() { return totalPlayers; }
    public void setTotalPlayers(int totalPlayers) { this.totalPlayers = totalPlayers; }
    public int getUpcoming() { return upcoming; }
    public void setUpcoming(int upcoming) { this.upcoming = upcoming; }
}
