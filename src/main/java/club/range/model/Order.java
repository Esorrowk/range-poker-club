package club.range.model;

import club.range.util.Dates;
import club.range.util.Fmt;

/** Заказ — покупка пакета фишек. */
public class Order {
    private int id;
    private int userId;
    private String userNickname;
    private int packageId;
    private String packageName;
    private int chips;
    private int amountRub;
    private String paymentMethod;
    private String cardLast4;
    private String status;
    private String createdAt;

    public String getNumber() { return String.format("R-%06d", id); }
    public String getAmountText() { return Fmt.rub(amountRub); }
    public String getChipsText() { return Fmt.num(chips); }
    public String getCreatedText() { return Dates.dateTime(createdAt); }
    public String getPaymentLabel() {
        return "SBP".equals(paymentMethod) ? "СБП" : "Карта •• " + (cardLast4 == null ? "" : cardLast4);
    }
    public String getStatusLabel() { return "PAID".equals(status) ? "Оплачен" : "Отменён"; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUserNickname() { return userNickname; }
    public void setUserNickname(String userNickname) { this.userNickname = userNickname; }
    public int getPackageId() { return packageId; }
    public void setPackageId(int packageId) { this.packageId = packageId; }
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    public int getChips() { return chips; }
    public void setChips(int chips) { this.chips = chips; }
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
}
