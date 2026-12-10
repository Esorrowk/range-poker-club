package club.range.model;

import club.range.util.Dates;
import club.range.util.Fmt;

/** Запись журнала движения фишек на балансе игрока. */
public class ChipTransaction {
    private int id;
    private int userId;
    private int amount;
    private String type;
    private String description;
    private String createdAt;

    public String getAmountText() { return Fmt.signed(amount); }
    public boolean isPositive() { return amount > 0; }
    public String getCreatedText() { return Dates.dateTime(createdAt); }
    public String getTypeLabel() {
        return switch (type) {
            case "PURCHASE" -> "Покупка";
            case "BUYIN" -> "Турнирный взнос";
            case "REFUND" -> "Возврат";
            case "BONUS" -> "Бонус";
            default -> "Корректировка";
        };
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getAmount() { return amount; }
    public void setAmount(int amount) { this.amount = amount; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
