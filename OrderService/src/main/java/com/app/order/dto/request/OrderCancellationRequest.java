package com.app.order.dto.request;

import java.time.LocalDateTime;

public class OrderCancellationRequest {

    private Long orderId;
    private String reason;
    private LocalDateTime placedAt;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getPlacedAt() {
        return placedAt;
    }

    public void setPlacedAt(LocalDateTime placedAt) {
        this.placedAt = placedAt;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public OrderCancellationRequest(Long orderId, String reason, LocalDateTime placedAt) {
        this.orderId = orderId;
        this.reason = reason;
        this.placedAt = placedAt;
    }

    public OrderCancellationRequest() {
    }
}
