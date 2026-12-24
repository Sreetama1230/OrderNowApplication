package com.app.order.dto.response;

import com.app.order.dto.request.OrderCancellationRequest;

import java.time.LocalDateTime;

public class OrderCancellationResponse {
    private Long orderId;
    private String message;
    private LocalDateTime placedAt;


    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getPlacedAt() {
        return placedAt;
    }

    public void setPlacedAt(LocalDateTime placedAt) {
        this.placedAt = placedAt;
    }

    public OrderCancellationResponse(Long orderId, String message, LocalDateTime placedAt) {
        this.orderId = orderId;
        this.message = message;
        this.placedAt = placedAt;
    }

    public OrderCancellationResponse() {
    }

    public static OrderCancellationResponse convertToOrderCancellationResponse(OrderCancellationRequest orderCancellationRequest){
        return new OrderCancellationResponse(orderCancellationRequest.getOrderId() , "cancellation request has been placed successfully", orderCancellationRequest.getPlacedAt());
    }
}
