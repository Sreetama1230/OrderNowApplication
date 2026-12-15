package com.app.ai.dto.client;

import com.app.core.entity.event.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDTO {

    private long orderId;

    private long userId;

    private List<OrderItemDTO> items;

    private OrderStatus orderStatus;

    private BigDecimal totalAmount;


    private LocalDateTime orderPlacedAt;


    private LocalDateTime deliveryTime;

    private String orderReferenceNo;


    private String deliveryAddress;


    public OrderDTO(long orderId, long userId, List<OrderItemDTO> items, OrderStatus orderStatus, BigDecimal totalAmount, LocalDateTime orderPlacedAt, String orderReferenceNo, LocalDateTime deliveryTime, String deliveryAddress) {
        this.orderId = orderId;
        this.userId = userId;
        this.items = items;
        this.orderStatus = orderStatus;
        this.totalAmount = totalAmount;
        this.orderPlacedAt = orderPlacedAt;
        this.orderReferenceNo = orderReferenceNo;
        this.deliveryTime = deliveryTime;
        this.deliveryAddress = deliveryAddress;
    }

    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public List<OrderItemDTO> getItems() {
        return items;
    }

    public void setItems(List<OrderItemDTO> items) {
        this.items = items;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getOrderPlacedAt() {
        return orderPlacedAt;
    }

    public void setOrderPlacedAt(LocalDateTime orderPlacedAt) {
        this.orderPlacedAt = orderPlacedAt;
    }

    public LocalDateTime getDeliveryTime() {
        return deliveryTime;
    }

    public void setDeliveryTime(LocalDateTime deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public String getOrderReferenceNo() {
        return orderReferenceNo;
    }

    public void setOrderReferenceNo(String orderReferenceNo) {
        this.orderReferenceNo = orderReferenceNo;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }
}
