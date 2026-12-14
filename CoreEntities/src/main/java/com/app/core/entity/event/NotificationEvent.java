package com.app.core.entity.event;

public class NotificationEvent {

    private Long  transactionId;
    private String message;
    private Long userId;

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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public NotificationEvent(Long transactionId, String message, Long userId) {
        this.transactionId = transactionId;
        this.message = message;
        this.userId = userId;
    }
}
