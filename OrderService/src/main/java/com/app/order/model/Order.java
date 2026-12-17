package com.app.order.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.app.core.entity.event.enums.OrderStatus;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
@Table(name = "orders")
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long orderId;
	@Column
	private long userId;

	@ElementCollection
	@CollectionTable(
			name = "order_items", joinColumns = @JoinColumn(name = "order_id"))
	private List<OrderItem> items;

	@Enumerated(EnumType.STRING)
	private OrderStatus orderStatus;

	@Column
	private BigDecimal totalAmount;

	@Column
	private LocalDateTime orderPlacedAt;

	@Column
	private LocalDateTime deliveryTime;

	@Column
	private String orderReferenceNo;

	@Column
	private String deliveryAddress;


	public long getOrderId() {
		return orderId;
	}


	public long getUserId() {
		return userId;
	}

	public void setUserId(long userId) {
		this.userId = userId;
	}

	public List<OrderItem> getItems() {
		return items;
	}

	public void setItems(List<OrderItem> items) {
		this.items = items;
	}

	public OrderStatus getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}

	public void setOrderId(long orderId) {
		this.orderId = orderId;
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

	public Order() {
	}

	public Order(long userId, List<OrderItem> items, OrderStatus orderStatus, BigDecimal totalAmount, LocalDateTime orderPlacedAt, LocalDateTime deliveryTime, String orderReferenceNo, String deliveryAddress) {
		this.userId = userId;
		this.items = items;
		this.orderStatus = orderStatus;
		this.totalAmount = totalAmount;
		this.orderPlacedAt = orderPlacedAt;
		this.deliveryTime = deliveryTime;
		this.orderReferenceNo = orderReferenceNo;
		this.deliveryAddress = deliveryAddress;
	}
}
