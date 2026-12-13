package com.app.order.model;

import com.app.order.dto.request.OrderItemRequest;
import com.app.order.dto.response.ProductDTO;
import com.app.order.jwt.JwtUserPrincipal;

import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public class OrderItem {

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

	public OrderItem(long productId, long quantity, BigDecimal unitPrice) {
		super();
		this.productId = productId;
		this.quantity = quantity;
		this.unitPrice = unitPrice;
	}
	public OrderItem() {
		super();
	}
	
	public static OrderItem convertToOrderItem(OrderItemRequest orderItemRequest ,  JwtUserPrincipal principal, ProductDTO productDTO) {
		return new OrderItem(orderItemRequest.getProductId() , orderItemRequest.getQuantity(),productDTO.getPriceAfterDiscount());
	}
	
}
