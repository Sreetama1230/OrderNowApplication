package com.app.order.kafka.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentRefundRequestEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public PaymentRefundRequestEventProducer(KafkaTemplate<String, Object> kafkaTemplate,
                                             @Value("${app.kafka.topic.payment-refund-request}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    Logger logger = LoggerFactory.getLogger(PaymentRefundRequestEventProducer.class);

    public void publishPaymentRefundRequest(Long orderId) {
        kafkaTemplate.send(topic , String.valueOf( orderId)
                , orderId).whenComplete((result , exception)->{
            if(exception != null) {
                logger.error(exception.getMessage());
            }else {
                logger.info("published order id: "+orderId);
            }
        });
    }

}
