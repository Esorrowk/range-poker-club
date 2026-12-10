package club.range.model;

import club.range.util.Dates;

/** Участие игрока в турнире и его результат. */
public class Registration {
    private int id;
    private int tournamentId;
    private int userId;
    private String registeredAt;
    private Integer place;
    private int knockouts;
    private int points;
    // данные игрока (для списка участников)
    private String nickname;
    private String fullName;
    private int rating;
    // данные турнира (для истории игрока)
    private String tournamentTitle;
    private String tournamentFormat;
    private String tournamentStart;
    private int buyIn;
    private int fieldSize;

    public String getTournamentDate() { return Dates.date(tournamentStart); }
    public boolean isWinner() { return place != null && place == 1; }
    public boolean isPodium() { return place != null && place <= 3; }
    public String getMedal() {
        if (place == null) return "";
        return switch (place) { case 1 -> "gold"; case 2 -> "silver"; case 3 -> "bronze"; default -> ""; };
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTournamentId() { return tournamentId; }
    public void setTournamentId(int tournamentId) { this.tournamentId = tournamentId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(String registeredAt) { this.registeredAt = registeredAt; }
    public Integer getPlace() { return place; }
    public void setPlace(Integer place) { this.place = place; }
    public int getKnockouts() { return knockouts; }
    public void setKnockouts(int knockouts) { this.knockouts = knockouts; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getTournamentTitle() { return tournamentTitle; }
    public void setTournamentTitle(String tournamentTitle) { this.tournamentTitle = tournamentTitle; }
    public String getTournamentFormat() { return tournamentFormat; }
    public void setTournamentFormat(String tournamentFormat) { this.tournamentFormat = tournamentFormat; }
    public String getTournamentStart() { return tournamentStart; }
    public void setTournamentStart(String tournamentStart) { this.tournamentStart = tournamentStart; }
    public int getBuyIn() { return buyIn; }
    public void setBuyIn(int buyIn) { this.buyIn = buyIn; }
    public int getFieldSize() { return fieldSize; }
    public void setFieldSize(int fieldSize) { this.fieldSize = fieldSize; }
}
