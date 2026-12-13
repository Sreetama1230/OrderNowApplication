package com.app.core.entity.event;

public class InventoryResultEvent {

	private Long orderId;
	private boolean successful;
	public Long getOrderId() {
		return orderId;
	}
	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public InventoryResultEvent() {
		super();
	}
	public boolean isSuccessful() {
		return successful;
	}
	public void setSuccessful(boolean successful) {
		this.successful = successful;
	}
	public InventoryResultEvent(Long orderId, boolean successful) {
		super();
		this.orderId = orderId;
		this.successful = successful;
	}
	
	
	
}
