package com.app.payment.kafka.consumer;

import com.app.core.entity.event.NotificationEvent;
import com.app.core.entity.event.enums.PaymentStatus;
import com.app.payment.dao.AccountRepository;
import com.app.payment.dao.PaymentRepository;
import com.app.payment.exception.PaymentNotFoundException;
import com.app.payment.kafka.producer.NotificationEventProducer;
import com.app.payment.model.Account;
import com.app.payment.model.Payment;
import com.app.payment.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentRefundRequestEventConsumer {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
            private AccountRepository accountRepository;
    @Autowired
            private NotificationEventProducer notificationEventProducer;

    Logger logger = LoggerFactory.getLogger(PaymentRefundRequestEventConsumer.class);

    @KafkaListener(groupId = "${spring.kafka.consumer.group-id}", topics = { "${app.kafka.topic.payment-refund-request}" })
    public void consume(Long orderId) {

      List<Payment> dbPayments =  paymentService.getPaymentByOrderId(orderId);
      boolean isFound = false;
      for(Payment payment : dbPayments){
          if(payment.getStatus().equals(PaymentStatus.SUCCESS)){
              isFound = true;
              Payment newPayment = new Payment();
              newPayment.setPaymentDetails(payment.getPaymentDetails());
              newPayment.setPaymentType(payment.getPaymentType());
              newPayment.setAmount(payment.getAmount());
              newPayment.setCreatedAt(LocalDateTime.now());

              newPayment.setUniqueKey(UUID.randomUUID().toString());
              newPayment.setOrderId(payment.getOrderId());
              newPayment.setUserId(payment.getUserId());
              newPayment.setStatus(PaymentStatus.REFUNDED);
              newPayment.setPaymentType(payment.getPaymentType());

              Account paymentAccount = payment.getAccount();
              paymentAccount.setAmount(paymentAccount.getAmount().add( payment.getAmount() ));
              accountRepository.save(paymentAccount);

              newPayment.setAccount(paymentAccount);
            Payment newSavedPayment=  paymentRepository.save(newPayment);

              notificationEventProducer.publishNotificationEvent(new NotificationEvent(newSavedPayment.getPaymentId() , "Payment refund has been processed for order id "+newSavedPayment.getOrderId(), newSavedPayment.getUserId()));
              break;
          }
      }

      if(!isFound){

          notificationEventProducer.publishNotificationEvent(new NotificationEvent(orderId , "Payment refund did not process successfully for order id "+orderId,dbPayments.get(0).getUserId() ));

          throw new PaymentNotFoundException("no success payment is present with the order id");
      }

    }

}
