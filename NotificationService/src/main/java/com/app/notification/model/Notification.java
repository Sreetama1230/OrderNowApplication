package com.app.notification.model;


import jakarta.persistence.*;

@Entity
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;
    @Column(nullable = false)
    private Long userId;
    @Column(nullable = false)
    private Long transactionId;
    @Column(nullable = false)
    private String message;

    @Column
    private boolean active;

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Notification(){

    }

    public Long getId() {
        return Id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public Notification(Long userId, Long transactionId, String message, boolean active) {
        this.userId = userId;
        this.transactionId = transactionId;
        this.message = message;
        this.active = active;
    }


}
