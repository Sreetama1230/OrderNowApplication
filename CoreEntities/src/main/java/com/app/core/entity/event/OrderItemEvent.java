package com.app.core.entity.event;

import java.math.BigDecimal;

public class OrderItemEvent {

	private long productId;
	private long quantity;
	private BigDecimal unitPrice;

	public long getProductId() {
		return productId;
	}

	public void setProductId(long productId) {
		this.productId = productId;
	}

	public long getQuantity() {
		return quantity;
	}

	public void setQuantity(long quantity) {
		this.quantity = quantity;
	}


	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(BigDecimal unitPrice) {
		this.unitPrice = unitPrice;
	}

	public OrderItemEvent(long productId, long quantity, BigDecimal unitPrice) {
		super();
		this.productId = productId;
		this.quantity = quantity;
		this.unitPrice = unitPrice;
	}

	public OrderItemEvent() {
		super();
	}

}
