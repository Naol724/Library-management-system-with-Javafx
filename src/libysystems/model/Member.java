package libysystems.model;

import java.time.LocalDateTime;

public class Member {

    private int id;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private LocalDateTime registrationDate;
    private String status;          // "Active", "Suspended", etc.

    // Default constructor
    public Member() {
    }

    // Most common constructor when adding new member
    public Member(String fullName, String email, String phone, String address) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.status = "Active";
    }

    // Full constructor (usually used when loading from database)
    public Member(int id, String fullName, String email, String phone,
                  String address, LocalDateTime registrationDate, String status) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.registrationDate = registrationDate;
        this.status = status;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public LocalDateTime getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDateTime registrationDate) { this.registrationDate = registrationDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return fullName + " (" + email + ") - " + status;
    }
}