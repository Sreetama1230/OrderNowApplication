package com.app.order.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.app.core.entity.event.*;
import com.app.core.entity.event.enums.OrderStatus;
import com.app.order.dto.request.*;
import com.app.order.dto.response.CheckOutResponse;
import com.app.order.dto.response.OrderCancellationResponse;
import com.app.order.dto.response.ProductDTO;
import com.app.order.kafka.producer.NotificationEventProducer;
import com.app.order.kafka.producer.ProductReleaseEventProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.app.core.entity.event.enums.PaymentStatus;
import com.app.order.client.ProductClient;
import com.app.order.exception.OrderNotFoundException;
import com.app.order.exception.ProductDetailsInvalid;
import com.app.order.jwt.JwtUserPrincipal;
import com.app.order.kafka.producer.PaymentRequestEventProducer;
import com.app.order.model.Order;
import com.app.order.model.OrderItem;
import com.app.order.service.dao.OrderDao;

import jakarta.transaction.Transactional;

@Service
public class OrderService {

	@Autowired
	private OrderDao dao;
	@Autowired
	private ProductClient productInterface;

	@Autowired
	private PaymentRequestEventProducer paymentRequestEventProducer;

	@Autowired
	private ProductReleaseEventProducer productReleaseEventProducer;

	@Autowired
	private NotificationEventProducer notificationEventProducer;


	// not publishing any events to kafka
	// items not yet reserved
	@Transactional
	public Order addToCartOrder(OrderRequest order, JwtUserPrincipal principal) {

		// order service will call product service via feign client
		List<OrderItem> orderItems = new ArrayList<>();
		for (OrderItemRequest orderItemRequest : order.getItems()) {
			ProductDTO productDTO = getProductById(orderItemRequest.getProductId());
			if (productDTO == null || orderItemRequest.getQuantity() > productDTO.getQuantity()) {
				throw new ProductDetailsInvalid("product quantity is not correct");
			}

			orderItems.add(OrderItem.convertToOrderItem(orderItemRequest, principal, productDTO));

		}

		Order savedOrder = dao.save(OrderRequest.convertToOrder(principal, orderItems, order));
		notificationEventProducer.publishNotificationEvent(new NotificationEvent(savedOrder.getOrderId() , "items are added to the cart (order_id = "+savedOrder.getOrderId()+")" ,principal.getUserId()));
		return savedOrder;
	}

	public CheckOutResponse checkout(OrderCheckOutRequest checkoutReq, JwtUserPrincipal principal) {
		// publish an event
		PaymentRequestEvent paymentRequestEvent = convertToPaymentRequestEvent(checkoutReq, principal);

		Order order = findPaymentIncompleteOrder(checkoutReq.getOrderId());
		paymentRequestEvent.setTotalAmount(order.getTotalAmount());
		paymentRequestEvent.setUniqueKey(UUID.randomUUID().toString());
		paymentRequestEventProducer.publishPaymentRequestEvent(paymentRequestEvent);
		return new CheckOutResponse(checkoutReq.getOrderId(), PaymentStatus.PENDING,
                "payment initiated", paymentRequestEvent.getUniqueKey());
	}

	public Order findPaymentIncompleteOrder(long orderId) {
		Optional<Order> optionalOrder = dao.findPaymentIncompleteOrder(orderId);
		if (optionalOrder.isPresent()) {
			return optionalOrder.get();
		}
		throw new OrderNotFoundException("order id is not correct: " + orderId);
	}

	public Order getOrderById(long id) {
		Optional<Order> optionalOrder = dao.findByOrderId(id);
		if (optionalOrder.isPresent()) {
			return optionalOrder.get();
		}
		throw new OrderNotFoundException("order id is not correct: " + id);
	}

	public Order getOrderByUserId(long id, long userId) {

        Optional<Order> optionalOrder = dao.findByOrderIdAndUserId(id, userId);
        if (optionalOrder.isPresent()) {
            return optionalOrder.get();
        }
        throw new OrderNotFoundException("order id is not correct");

    }

	public OrderCancellationResponse cancelOrder(OrderCancellationRequest orderCancellationRequest ){

		orderCancellationRequest.setPlacedAt(LocalDateTime.now());
	Optional<Order> dbOrder =	dao.findByIdWithItems(orderCancellationRequest.getOrderId());
	if(dbOrder.isPresent()){
		//product release -> payment refund
		ProductReleaseEvent productReleaseEvent=new ProductReleaseEvent();
		productReleaseEvent.setOrderId(orderCancellationRequest.getOrderId());
		Optional<Order> dbOrderWithItems = dao.findByIdWithItems(orderCancellationRequest.getOrderId());
		List<OrderItem> orderItemEvents =  dbOrderWithItems.get().getItems();
		List<OrderItemEvent> orderItemEventList =
				orderItemEvents.stream().map(orderItem -> convertToOrderItemEvent(orderItem)).toList();
		productReleaseEvent.setItems(orderItemEventList);
		dbOrder.get().setOrderStatus(OrderStatus.CANCEL_REQUESTED);

		dao.save(dbOrder.get());
		productReleaseEventProducer.publishProductReleaseEvent(productReleaseEvent);
		notificationEventProducer.publishNotificationEvent(new NotificationEvent(dbOrder.get().getOrderId(),"Order cancellation request has been placed successfully", dbOrder.get().getUserId()));


	}else{
		throw new OrderNotFoundException("Order id is not correct");
	}
		return OrderCancellationResponse.convertToOrderCancellationResponse(orderCancellationRequest);
	}


	public List<Order> getOrdesByUserId(long userId) {
		return  dao.findByUserId(userId);
	}

	@Transactional
	public Order updateOrder(Order order) {
		return dao.save(order);
	}

	@Transactional
	public Order getOrderByIdWithItems(long id) {
		return dao.findByIdWithItems(id).orElseThrow(() -> new OrderNotFoundException("Order not found: " + id));
	}

	public ProductDTO getProductById(long id) {
		try {
			return productInterface.getProductById(id);
		} catch (Exception exception) {

			throw exception;

		}

	}

	public static OrderEvent convertFromOrderToOrderEvent(Order order) {
		OrderEvent event = new OrderEvent();

		List<OrderItemEvent> itemEvents = order.getItems().stream().map(e -> OrderService.convertToOrderItemEvent(e))
				.toList();

		BigDecimal totalAmount = BigDecimal.ZERO;
		for (OrderItemEvent itemEvent : itemEvents) {
			totalAmount = totalAmount .add( itemEvent.getUnitPrice().multiply( new BigDecimal(itemEvent.getQuantity() ) ));
		}
		event.setItems(itemEvents);
		event.setOrderId(order.getOrderId());
		event.setUserId(order.getUserId());
		event.setTotalAmount(totalAmount);
		return event;

	}

	public static PaymentRequestEvent convertToPaymentRequestEvent(OrderCheckOutRequest orderCheckOutRequest,
			JwtUserPrincipal principal) {
		PaymentRequestEvent event = new PaymentRequestEvent();

		event.setAccountId(orderCheckOutRequest.getAccountId());
		event.setOrderId(orderCheckOutRequest.getOrderId());
		event.setPaymentType(orderCheckOutRequest.getPaymentType());
		event.setUserId(principal.getUserId());
		return event;

	}

	public static OrderItemEvent convertToOrderItemEvent(OrderItem item) {

		return new OrderItemEvent(item.getProductId(), item.getQuantity(), item.getUnitPrice());
	}
}
