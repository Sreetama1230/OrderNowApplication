package com.app.payment.unit.service;

import com.app.core.entity.event.NotificationEvent;
import com.app.core.entity.event.PaymentRequestEvent;
import com.app.core.entity.event.PaymentResultEvent;
import com.app.core.entity.event.enums.AccountType;
import com.app.core.entity.event.enums.PaymentStatus;
import com.app.core.entity.event.enums.PaymentType;
import com.app.payment.dao.PaymentRepository;
import com.app.payment.dto.PaymentRequest;
import com.app.payment.exception.AccountNotFoundException;
import com.app.payment.exception.AccountTypeInvalidException;
import com.app.payment.kafka.producer.NotificationEventProducer;
import com.app.payment.kafka.producer.OrderCancellationProducer;
import com.app.payment.kafka.producer.PaymentResultProducer;
import com.app.payment.model.Account;
import com.app.payment.model.Payment;
import com.app.payment.service.AccountService;
import com.app.payment.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTests {

    @Mock
    private  PaymentRepository repository;
    @Mock
    private  AccountService accountService;
    @Mock
    private  PaymentResultProducer paymentResponseProducer;
    @Mock
    private  OrderCancellationProducer cancellationProducer;
    @Mock
    private  NotificationEventProducer notificationEventProducer;


    @InjectMocks
    private PaymentService paymentService;



    private PaymentRequestEvent paymentRequest;
    private Payment payment;
    private Account account;

    @BeforeEach
    void setUp(){
         paymentRequest = new PaymentRequestEvent(1L,  1L ,1L, PaymentType.UPI, new BigDecimal("100.00"));
         payment= new Payment();
         payment.setPaymentType(PaymentType.UPI);
         payment.setOrderId(1L);
         payment.setAmount(paymentRequest.getTotalAmount());
         payment.setUniqueKey(UUID.randomUUID().toString());
         payment.setCreatedAt(LocalDateTime.now());
         payment.setPaymentDetails("payment details");
         payment.setStatus(PaymentStatus.PENDING);
         payment.setPaymentId(1L);
            payment.setUserId(1L);
        account = new Account(AccountType.SAVINGS , new BigDecimal("120.00"),1L,"account-name");

    }
    @Test
    void testCreatePayment(){
        paymentRequest.setUniqueKey(UUID.randomUUID().toString());
        when(repository.findByUniqueKey(paymentRequest.getUniqueKey())).thenReturn(Optional.empty());
        when(accountService.getByAccountIdAndUserId(paymentRequest.getAccountId(),
                paymentRequest.getUserId())).thenReturn(account);


        when(repository.save(any(Payment.class))).thenReturn(payment);

        Payment newPayment = paymentService.createPayment(paymentRequest);
        ArgumentCaptor<NotificationEvent> notificationEventArgumentCaptor = ArgumentCaptor.forClass(NotificationEvent.class);
        ArgumentCaptor<PaymentResultEvent> paymentResultEventArgumentCaptor = ArgumentCaptor.forClass(PaymentResultEvent.class);
        verify(notificationEventProducer).publishNotificationEvent(notificationEventArgumentCaptor.capture());
        NotificationEvent notificationEvent = notificationEventArgumentCaptor.getValue();
        verify(paymentResponseProducer).publishPaymentResult(paymentResultEventArgumentCaptor.capture());
        PaymentResultEvent paymentResultEvent = paymentResultEventArgumentCaptor.getValue();

        assertEquals("Payment request has been completed for order id 1",notificationEvent.getMessage());
        assertEquals(1, paymentResultEvent.getPaymentId());
        assertEquals( payment.getPaymentId(), newPayment.getPaymentId());
        assertEquals( payment.getPaymentDetails(), newPayment.getPaymentDetails());

    }


    @Test
    void testCreatePaymentWithAccountNotFoundException(){
        paymentRequest.setAccountId(0);
        paymentRequest.setUniqueKey(UUID.randomUUID().toString());
        when(repository.findByUniqueKey(paymentRequest.getUniqueKey())).thenReturn(Optional.empty());

        when(repository.save(any(Payment.class))).thenReturn(payment);

        Payment dbPayment = paymentService.createPayment(paymentRequest);


        ArgumentCaptor<NotificationEvent> notificationEventArgumentCaptor = ArgumentCaptor.forClass(NotificationEvent.class);
        ArgumentCaptor<PaymentResultEvent> paymentResultEventArgumentCaptor = ArgumentCaptor.forClass(PaymentResultEvent.class);
        verify(notificationEventProducer).publishNotificationEvent(notificationEventArgumentCaptor.capture());
        NotificationEvent notificationEvent = notificationEventArgumentCaptor.getValue();
        verify(paymentResponseProducer).publishPaymentResult(paymentResultEventArgumentCaptor.capture());
        PaymentResultEvent paymentResultEvent = paymentResultEventArgumentCaptor.getValue();

        assertEquals("account can not be null as the payment mode is not cash on delivery" , paymentResultEvent.getMessage());
        assertEquals("Payment request has been cancelled for order id 1",notificationEvent.getMessage());
        assertEquals(1, paymentResultEvent.getPaymentId());
        assertEquals(1L, dbPayment.getPaymentId());
        assertEquals(1L, dbPayment.getOrderId());

    }

    @Test
    void testCreatePaymentWithAccountTypeInvalidException(){

        paymentRequest.setUniqueKey(UUID.randomUUID().toString());
        account.setAccountType(AccountType.CREDIT_CARD_ACCOUNT);
        when(repository.findByUniqueKey(paymentRequest.getUniqueKey())).thenReturn(Optional.empty());
        when(accountService.getByAccountIdAndUserId(paymentRequest.getAccountId(),
                paymentRequest.getUserId())).thenReturn(account);

        when(repository.save(any(Payment.class))).thenReturn(payment);

       Payment dbPayment =
            paymentService.createPayment(paymentRequest);

        ArgumentCaptor<NotificationEvent> notificationEventArgumentCaptor = ArgumentCaptor.forClass(NotificationEvent.class);
        ArgumentCaptor<PaymentResultEvent> paymentResultEventArgumentCaptor = ArgumentCaptor.forClass(PaymentResultEvent.class);
        verify(notificationEventProducer).publishNotificationEvent(notificationEventArgumentCaptor.capture());
        NotificationEvent notificationEvent = notificationEventArgumentCaptor.getValue();
        verify(paymentResponseProducer).publishPaymentResult(paymentResultEventArgumentCaptor.capture());
        PaymentResultEvent paymentResultEvent = paymentResultEventArgumentCaptor.getValue();


        assertEquals("Payment request has been cancelled for order id 1",notificationEvent.getMessage());
        assertEquals(1L, paymentResultEvent.getPaymentId());
        assertEquals("account type is not correct" , paymentResultEvent.getMessage());
        assertEquals(1L, dbPayment.getPaymentId());
        assertEquals(1L, dbPayment.getOrderId());

    }

    @Test
    void testCreatePaymentWithInsufficientAmountException(){

        paymentRequest.setUniqueKey(UUID.randomUUID().toString());
        account.setAmount(new BigDecimal("20.00"));

        when(repository.findByUniqueKey(paymentRequest.getUniqueKey())).thenReturn(Optional.empty());
        when(accountService.getByAccountIdAndUserId(paymentRequest.getAccountId(),
                paymentRequest.getUserId())).thenReturn(account);

        when(repository.save(any(Payment.class))).thenReturn(payment);

        Payment dbPayment =
                paymentService.createPayment(paymentRequest);

        ArgumentCaptor<NotificationEvent> notificationEventArgumentCaptor = ArgumentCaptor.forClass(NotificationEvent.class);
        ArgumentCaptor<PaymentResultEvent> paymentResultEventArgumentCaptor = ArgumentCaptor.forClass(PaymentResultEvent.class);
        verify(notificationEventProducer).publishNotificationEvent(notificationEventArgumentCaptor.capture());
        NotificationEvent notificationEvent = notificationEventArgumentCaptor.getValue();
        verify(paymentResponseProducer).publishPaymentResult(paymentResultEventArgumentCaptor.capture());
        PaymentResultEvent paymentResultEvent = paymentResultEventArgumentCaptor.getValue();


        assertEquals("Payment request has been cancelled for order id 1",notificationEvent.getMessage());
        assertEquals(1L, paymentResultEvent.getPaymentId());
        assertEquals("Insufficient Amount!" , paymentResultEvent.getMessage());
        assertEquals(1L, dbPayment.getPaymentId());
        assertEquals(1L, dbPayment.getOrderId());

    }


    @Test
    void testGetPaymentByUserId(){
        when(repository.findByUserId(1L)).thenReturn(  List.of(payment));

      List<Payment> payments =  paymentService.getPaymentByUserId(1L);

      assertEquals(payment.getPaymentId() , payments.get(0).getPaymentId());
      assertEquals(payment.getUserId() , payments.get(0).getUserId());


    }
@Test
    void testGetPaymentByOrderId(){
    when(repository.findByOrderId(1L)).thenReturn(List.of(payment));

    List<Payment> payments =  paymentService.getPaymentByOrderId(1L);

    assertEquals(payment.getPaymentId() , payments.get(0).getPaymentId());
    assertEquals(payment.getUserId() , payments.get(0).getUserId());
}

@Test
    void testGetPaymentById(){
        when(repository.findById(1L)).thenReturn(Optional.of(payment));
     Payment dbPayment =   paymentService.getPaymentById(1L,1L);
     assertEquals(1L, dbPayment.getPaymentId());
     assertEquals(1L, dbPayment.getUserId());
     assertEquals("payment details", dbPayment.getPaymentDetails());
}

@Test
    void testGetPaymentByUniqueId(){
        when(repository.findByUniqueKey(anyString())).thenReturn( Optional.of( payment));
        Payment dbPayment = paymentService.getPaymentByUniqueId(UUID.randomUUID().toString() , 1L);
        assertEquals(payment.getPaymentId() , dbPayment.getPaymentId());
        assertEquals(payment.getPaymentDetails() , dbPayment.getPaymentDetails());
        assertEquals(payment.getPaymentType() , dbPayment.getPaymentType());

}

@Test
    void testGetPaymentByUserIdAndOrderId(){
        when(repository.findByUserIdAndOrderId(1L, 1L)).thenReturn(  List.of( payment));
      List<Payment> paymentList =  paymentService.getPaymentByUserIdAndOrderId(1L, 1L);
      assertEquals(payment.getPaymentType() , paymentList.get(0).getPaymentType());
      assertEquals(payment.getOrderId() , paymentList.get(0).getOrderId());
      assertEquals(payment.getUserId() , paymentList.get(0).getUserId());

}
}
