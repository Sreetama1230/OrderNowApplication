package com.app.product.kafka.service.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.app.core.entity.event.OrderItemEvent;
import com.app.core.entity.event.ProductReleaseEvent;
import com.app.core.entity.event.InventoryResultEvent;
import com.app.product.kafka.service.producer.ProductReleaseEventResultProducer;
import com.app.product.model.Product;
import com.app.product.service.ProductService;

@Service
public class ProductReleaseEventConsumer {

	@Autowired
	private ProductService productService;

	@Autowired
	private ProductReleaseEventResultProducer productReleaseEventResultProducer;

	Logger logger = LoggerFactory.getLogger(ProductReleaseEventConsumer.class);

	@KafkaListener(groupId = "${spring.kafka.consumer.group-id}", topics = {
			"${app.kafka.topic.product-release-request}" })
	public void consume(ProductReleaseEvent productReleaseEvent) {
		InventoryResultEvent productReservationResultEvent = new InventoryResultEvent();
		productReservationResultEvent.setOrderId(productReleaseEvent.getOrderId());
		
		try {
			for (OrderItemEvent orderItemEvent : productReleaseEvent.getItems()) {
				Product product = productService.getById(orderItemEvent.getProductId());
				product.setQuantity(product.getQuantity() + orderItemEvent.getQuantity());
				productService.updateProduct(product);
			}
			productReservationResultEvent.setSuccessful(true);

		} catch (Exception exception) {
			logger.error("exception occurred while iterating the ordered items "+exception.getMessage());
			productReservationResultEvent.setSuccessful(false);
		}

		productReleaseEventResultProducer.publishProductReservationResultEvent(productReservationResultEvent);

	}

}
