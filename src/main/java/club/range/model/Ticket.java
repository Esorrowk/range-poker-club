package club.range.model;

import club.range.util.Dates;
import club.range.util.Fmt;

/** Билет — купленный вход на турнир. */
public class Ticket {
    private int id;
    private int userId;
    private String userNickname;
    private int tournamentId;
    private int amountRub;
    private String paymentMethod;
    private String cardLast4;
    private String status = "PAID";
    private String createdAt;
    private String refundedAt;
    // данные турнира (для показа билета)
    private String tournamentTitle;
    private String tournamentFormat;
    private String tournamentStart;
    private String tournamentStatus;
    private String clubCity;
    private String clubAddress;

    public String getNumber() { return String.format("T-%06d", id); }
    public String getAmountText() { return Fmt.price(amountRub); }
    public String getCreatedText() { return Dates.dateTime(createdAt); }
    public String getRefundedText() { return Dates.dateTime(refundedAt); }
    public String getStartText() { return Dates.full(tournamentStart); }
    public String getDay() { return Dates.day(tournamentStart); }
    public String getMonth() { return Dates.monthShort(tournamentStart); }
    public String getTime() { return Dates.time(tournamentStart); }

    public String getPaymentLabel() {
        return switch (paymentMethod) {
            case "FREE" -> "Без оплаты";
            case "SBP" -> "СБП";
            default -> "Карта •• " + (cardLast4 == null ? "" : cardLast4);
        };
    }

    public boolean isRefunded() { return "REFUNDED".equals(status); }
    /** Билет действует: оплачен, а турнир ещё не завершён. */
    public boolean isActive() { return !isRefunded() && "OPEN".equals(tournamentStatus); }
    /** Вернуть билет можно только до начала турнира. */
    public boolean isRefundable() { return isActive() && !Dates.isPast(tournamentStart); }
    public String getStatusLabel() {
        if (isRefunded()) return "Возвращён";
        return isActive() ? "Действует" : "Использован";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUserNickname() { return userNickname; }
    public void setUserNickname(String userNickname) { this.userNickname = userNickname; }
    public int getTournamentId() { return tournamentId; }
    public void setTournamentId(int tournamentId) { this.tournamentId = tournamentId; }
    public int getAmountRub() { return amountRub; }
    public void setAmountRub(int amountRub) { this.amountRub = amountRub; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getCardLast4() { return cardLast4; }
    public void setCardLast4(String cardLast4) { this.cardLast4 = cardLast4; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getRefundedAt() { return refundedAt; }
    public void setRefundedAt(String refundedAt) { this.refundedAt = refundedAt; }
    public String getTournamentTitle() { return tournamentTitle; }
    public void setTournamentTitle(String tournamentTitle) { this.tournamentTitle = tournamentTitle; }
    public String getTournamentFormat() { return tournamentFormat; }
    public void setTournamentFormat(String tournamentFormat) { this.tournamentFormat = tournamentFormat; }
    public String getTournamentStart() { return tournamentStart; }
    public void setTournamentStart(String tournamentStart) { this.tournamentStart = tournamentStart; }
    public String getTournamentStatus() { return tournamentStatus; }
    public void setTournamentStatus(String tournamentStatus) { this.tournamentStatus = tournamentStatus; }
    public String getClubCity() { return clubCity; }
    public void setClubCity(String clubCity) { this.clubCity = clubCity; }
    public String getClubAddress() { return clubAddress; }
    public void setClubAddress(String clubAddress) { this.clubAddress = clubAddress; }
}
