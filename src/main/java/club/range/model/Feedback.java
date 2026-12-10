package club.range.model;

import club.range.util.Dates;

/** Сообщение с формы обратной связи на странице контактов. */
public class Feedback {
    private int id;
    private String name;
    private String email;
    private String topic;
    private String message;
    private boolean read;
    private String createdAt;

    public String getCreatedText() { return Dates.dateTime(createdAt); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
