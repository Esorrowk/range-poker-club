package club.range.model;

import club.range.util.Dates;
import club.range.util.Fmt;

/** Пользователь сайта: игрок клуба или администратор. */
public class User {
    private int id;
    private String email;
    private String nickname;
    private String fullName;
    private String phone;
    private String city;
    private String passwordHash;
    private String role = "PLAYER";
    private int rating = 1000;
    private String createdAt;
    // сводка по билетам (для списка игроков в админ-панели)
    private int ticketCount;
    private int spentRub;

    public boolean isAdmin() { return "ADMIN".equals(role); }

    /** Инициалы для аватара: «Алексей Смирнов» → «АС». */
    public String getInitials() {
        String src = fullName != null && !fullName.isBlank() ? fullName : nickname;
        if (src == null || src.isBlank()) return "?";
        String[] parts = src.trim().split("\\s+");
        String r = parts[0].substring(0, 1);
        if (parts.length > 1) r += parts[1].substring(0, 1);
        return r.toUpperCase();
    }

    public String getSpentText() { return Fmt.rub(spentRub); }
    public String getCreatedDate() { return Dates.date(createdAt); }
    public String getRoleLabel() { return isAdmin() ? "Администратор" : "Игрок"; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public int getTicketCount() { return ticketCount; }
    public void setTicketCount(int ticketCount) { this.ticketCount = ticketCount; }
    public int getSpentRub() { return spentRub; }
    public void setSpentRub(int spentRub) { this.spentRub = spentRub; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
