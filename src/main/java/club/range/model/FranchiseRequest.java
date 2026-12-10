package club.range.model;

import club.range.util.Dates;

/** Заявка на открытие клуба по франшизе. */
public class FranchiseRequest {
    private int id;
    private String name;
    private String phone;
    private String email;
    private String city;
    private String packageName;
    private String message;
    private String status = "NEW";
    private String createdAt;

    public String getCreatedText() { return Dates.dateTime(createdAt); }
    public String getStatusLabel() {
        return switch (status) { case "IN_WORK" -> "В работе"; case "DONE" -> "Обработана"; default -> "Новая"; };
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
