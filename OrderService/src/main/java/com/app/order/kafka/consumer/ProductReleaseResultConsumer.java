package com.app.order.kafka.consumer;



import com.app.core.entity.event.InventoryResultEvent;
import com.app.core.entity.event.enums.OrderStatus;
import com.app.order.kafka.producer.PaymentRefundRequestEventProducer;
import com.app.order.model.Order;
import com.app.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;


@Service
public class ProductReleaseResultConsumer {

    @Autowired
    private OrderService orderService;

    @Autowired
    private PaymentRefundRequestEventProducer paymentRefundRequest;

    @KafkaListener(groupId = "${spring.kafka.consumer.group-id}", topics = { "${app.kafka.topic.product-release-result}" })
    public void consume(InventoryResultEvent productReleaseResultEvent) {

        if(productReleaseResultEvent.isSuccessful()){
            Order order = orderService.getOrderByIdWithItems(productReleaseResultEvent.getOrderId());
            order.setOrderStatus(OrderStatus.CANCELLED);
            orderService.updateOrder(order);
            // if product release result is successful then publish another event to payment service
            paymentRefundRequest.publishPaymentRefundRequest(productReleaseResultEvent.getOrderId());

        }else{
            throw new RuntimeException("Something went wrong: product release result is not not successful");
        }
    }

}
