package com.app.order.dto.response;

import com.app.core.entity.event.enums.PaymentStatus;

public class CheckOutResponse {

	private long orderId;
	private PaymentStatus paymentStatus;
	private String message;
	private String paymentReferenceNo;
	
	public PaymentStatus getPaymentStatus() {
		return paymentStatus;
	}
	public void setPaymentStatus(PaymentStatus paymentStatus) {
		this.paymentStatus = paymentStatus;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}

	public String getPaymentReferenceNo() {
		return paymentReferenceNo;
	}

	public void setPaymentReferenceNo(String paymentReferenceNo) {
		this.paymentReferenceNo = paymentReferenceNo;
	}

	public long getOrderId() {
		return orderId;
	}
	public void setOrderId(long orderId) {
		this.orderId = orderId;
	}
	public CheckOutResponse() {
		super();
	}

	public CheckOutResponse(long orderId, PaymentStatus paymentStatus, String message, String paymentReferenceNo) {
		this.orderId = orderId;
		this.paymentStatus = paymentStatus;
		this.message = message;
		this.paymentReferenceNo = paymentReferenceNo;
	}
}
