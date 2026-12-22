package kz.pvz.model;

import java.time.LocalDateTime;

public class Client {
    private int id;
    private String fullName;
    private String phone;
    private String email;
    private final LocalDateTime createdAt;

    public Client(int id, String fullName, String phone, String email, LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.createdAt = createdAt;
    }

    public Client(String fullName, String phone, String email) {
        this(0, fullName, phone, email, LocalDateTime.now());
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return fullName + " (" + phone + ")";
    }
}
