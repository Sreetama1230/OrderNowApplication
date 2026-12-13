package com.app.core.entity.event;

import java.math.BigDecimal;
import java.util.List;

public class OrderEvent {
	private long orderId;
	private long userId;
	private List<OrderItemEvent> items;
	private BigDecimal totalAmount;
	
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

	public List<OrderItemEvent> getItems() {
		return items;
	}

	public void setItems(List<OrderItemEvent> items) {
		this.items = items;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

	public OrderEvent(long orderId, long userId, List<OrderItemEvent> items, BigDecimal totalAmount) {
		super();
		this.orderId = orderId;
		this.userId = userId;
		this.items = items;
		this.totalAmount = totalAmount;
	}

	public OrderEvent() {
		super();
	}


}
