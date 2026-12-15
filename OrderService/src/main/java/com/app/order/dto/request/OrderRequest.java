package com.app.order.dto.request;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.app.core.entity.event.enums.OrderStatus;
import com.app.order.jwt.JwtUserPrincipal;
import com.app.order.model.Order;
import com.app.order.model.OrderItem;

public class OrderRequest {

	private List<OrderItemRequest> items;
	private String deliveryAddress;

	public List<OrderItemRequest> getItems() {
		return items;
	}

	public void setItems(List<OrderItemRequest> items) {
		this.items = items;
	}


	public String getDeliveryAddress() {
		return deliveryAddress;
	}

	public void setDeliveryAddress(String deliveryAddress) {
		this.deliveryAddress = deliveryAddress;
	}

	public static Order convertToOrder(JwtUserPrincipal jwtUserPrincipal,
									   List<OrderItem> orderItems, OrderRequest orderRequest ){
		Order order = new Order();
		order.setOrderStatus(OrderStatus.PAYMENT_PENDING);
		order.setItems(orderItems);
		order.setDeliveryAddress(orderRequest.getDeliveryAddress());
		BigDecimal totalAmount = BigDecimal.ZERO;
		for(OrderItem orderItem : orderItems) {
			totalAmount =	totalAmount.add( orderItem.getUnitPrice().multiply( new BigDecimal(orderItem.getQuantity())));
		}	

		order.setTotalAmount(totalAmount);
		order.setUserId(jwtUserPrincipal.getUserId());
		order.setOrderPlacedAt(LocalDateTime.now());
		order.setOrderReferenceNo("ORDERREF#"+ UUID.randomUUID());
		order.setDeliveryTime(LocalDateTime.now().plusDays(7));
		return order;
	}
	



}
