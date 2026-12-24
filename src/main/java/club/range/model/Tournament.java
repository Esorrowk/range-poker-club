package club.range.model;

import club.range.util.Dates;
import club.range.util.Fmt;

/** Турнир по спортивному покеру. */
public class Tournament {
    private int id;
    private String title;
    private String format;
    private String startAt;
    private int priceRub;
    private int startingStack;
    private int maxPlayers;
    private Integer clubId;
    private String clubCity;
    private String clubAddress;
    private String status = "OPEN";
    private String description;
    private int registeredCount;

    public String getFormatLabel() {
        if (format == null) return "";
        return switch (format) {
            case "KNOCKOUT" -> "Knockout";
            case "DEEPSTACK" -> "Deepstack";
            case "TURBO" -> "Turbo";
            default -> "Freezeout";
        };
    }
    public String getFormatHint() {
        if (format == null) return "";
        return switch (format) {
            case "KNOCKOUT" -> "Бонусные очки рейтинга за каждого выбитого соперника";
            case "DEEPSTACK" -> "Глубокие стеки и длинные уровни блайндов";
            case "TURBO" -> "Короткие уровни по 10 минут";
            default -> "Классический турнир без повторных входов";
        };
    }
    public String getStatusLabel() {
        return switch (status) {
            case "FINISHED" -> "Завершён";
            case "CANCELLED" -> "Отменён";
            default -> isStarted() ? "Начался" : isFull() ? "Мест нет" : "Билеты в продаже";
        };
    }

    public boolean isOpen() { return "OPEN".equals(status); }
    public boolean isFinished() { return "FINISHED".equals(status); }
    public boolean isStarted() { return Dates.isPast(startAt); }
    /** Билет можно купить: турнир открыт, не начался, есть места. */
    public boolean isOnSale() { return isOpen() && !isStarted() && !isFull(); }
    public boolean isFree() { return priceRub == 0; }
    public boolean isFull() { return registeredCount >= maxPlayers; }
    public int getSpotsLeft() { return Math.max(0, maxPlayers - registeredCount); }
    public int getFillPercent() { return maxPlayers == 0 ? 0 : Math.min(100, registeredCount * 100 / maxPlayers); }

    public String getDay() { return Dates.day(startAt); }
    public String getMonth() { return Dates.monthShort(startAt); }
    public String getTime() { return Dates.time(startAt); }
    public String getWeekday() { return Dates.weekday(startAt); }
    public String getStartText() { return Dates.full(startAt); }
    public String getStartDate() { return Dates.date(startAt); }
    public String getStartInput() { return Dates.inputValue(startAt); }
    public String getPriceText() { return Fmt.price(priceRub); }
    public String getStackText() { return Fmt.num(startingStack); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
    public String getStartAt() { return startAt; }
    public void setStartAt(String startAt) { this.startAt = startAt; }
    public int getPriceRub() { return priceRub; }
    public void setPriceRub(int priceRub) { this.priceRub = priceRub; }
    public int getStartingStack() { return startingStack; }
    public void setStartingStack(int startingStack) { this.startingStack = startingStack; }
    public int getMaxPlayers() { return maxPlayers; }
    public void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; }
    public Integer getClubId() { return clubId; }
    public void setClubId(Integer clubId) { this.clubId = clubId; }
    public String getClubCity() { return clubCity; }
    public void setClubCity(String clubCity) { this.clubCity = clubCity; }
    public String getClubAddress() { return clubAddress; }
    public void setClubAddress(String clubAddress) { this.clubAddress = clubAddress; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getRegisteredCount() { return registeredCount; }
    public void setRegisteredCount(int registeredCount) { this.registeredCount = registeredCount; }
}
