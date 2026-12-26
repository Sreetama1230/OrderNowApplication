package com.app.order.unit.service;

import com.app.core.entity.event.NotificationEvent;
import com.app.core.entity.event.PaymentRequestEvent;
import com.app.core.entity.event.ProductReleaseEvent;
import com.app.core.entity.event.enums.OrderStatus;
import com.app.core.entity.event.enums.PaymentStatus;
import com.app.core.entity.event.enums.PaymentType;
import com.app.order.client.ProductClient;
import com.app.order.dto.request.OrderCancellationRequest;
import com.app.order.dto.request.OrderCheckOutRequest;
import com.app.order.dto.request.OrderItemRequest;
import com.app.order.dto.request.OrderRequest;
import com.app.order.dto.response.CheckOutResponse;
import com.app.order.dto.response.OrderCancellationResponse;
import com.app.order.dto.response.ProductDTO;
import com.app.order.exception.OrderNotFoundException;
import com.app.order.jwt.JwtUserPrincipal;
import com.app.order.kafka.producer.NotificationEventProducer;
import com.app.order.kafka.producer.PaymentRequestEventProducer;
import com.app.order.kafka.producer.ProductReleaseEventProducer;
import com.app.order.model.Order;
import com.app.order.model.OrderItem;
import com.app.order.service.OrderLookUpService;
import com.app.order.service.OrderService;
import com.app.order.service.dao.OrderDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {


    @Mock
    private OrderDao dao;

    @Mock
    private ProductClient productInterface;

    @Mock
    private PaymentRequestEventProducer paymentRequestEventProducer;

    @Mock
    private ProductReleaseEventProducer productReleaseEventProducer;

    @Mock
    private NotificationEventProducer notificationEventProducer;

    @Mock
    private OrderLookUpService orderLookUpService;



    @InjectMocks
    private OrderService orderService;

   private OrderRequest orderRequest;
    private ProductDTO productDTO;
    private Order order;
  private   JwtUserPrincipal principal;
    List<OrderItem> orderItems;
    @BeforeEach
    void setUp(){

    principal = new JwtUserPrincipal();
        principal.setUsername("username-test");
        principal.setUserId(1L);

         List<OrderItemRequest> items = new ArrayList<>();
         items.add(new OrderItemRequest(1L, 10L));
         orderRequest = new OrderRequest();
         orderRequest.setDeliveryAddress("delivery address");
         orderRequest.setItems(items);

        productDTO = new ProductDTO();
        productDTO.setId(1L);
        productDTO.setName("product-name");
        productDTO.setBrandName("brand-name");
        productDTO.setQuantity(10L);
        productDTO.setSeller(2L);
        productDTO.setPriceAfterDiscount(new BigDecimal("20.00"));


        orderItems  = new ArrayList<>();

        orderItems.add(new OrderItem(1L , 1L, new BigDecimal("2.5")));

        order = new Order(1L, orderItems , OrderStatus.PAYMENT_PENDING , new BigDecimal("2.5") ,
                LocalDateTime.now() , LocalDateTime.now().plusDays(7), UUID.randomUUID().toString(), "delivery address");
        order.setOrderId(1L);

    }
    @Test
    public void testAddToCartOrder(){
        when(orderLookUpService.getProductById(anyLong())).thenReturn(productDTO);



        Order od = OrderRequest.convertToOrder(principal, orderItems, orderRequest);
        when(dao.save(any(Order.class))).thenReturn(order);

       Order savedOrder = orderService.addToCartOrder(orderRequest , principal);
        ArgumentCaptor<NotificationEvent> captor = ArgumentCaptor.forClass(NotificationEvent.class);
        verify(notificationEventProducer).publishNotificationEvent(captor.capture());
        NotificationEvent event = captor.getValue();
        assertEquals(1L, order.getOrderId());
        assertEquals(1L, savedOrder.getOrderId());
        assertEquals(1L, event.getTransactionId());
        assertEquals("items are added to the cart (order_id = "+savedOrder.getOrderId()+")" , event.getMessage());
    }

    @Test
    void testCheckout(){

        OrderCheckOutRequest checkOutReq = new OrderCheckOutRequest();
        checkOutReq.setOrderId(1L);
        checkOutReq.setAccountId(1L);
        checkOutReq.setPaymentType(PaymentType.CASH_ON_DELIVERY);

        List<OrderItem> orderItems = new ArrayList<>();

        orderItems.add(new OrderItem(1L , 1L, new BigDecimal("2.5")));

        order = new Order(1L, orderItems , OrderStatus.PAYMENT_PENDING , new BigDecimal("2.5") ,
                LocalDateTime.now() , LocalDateTime.now().plusDays(7), UUID.randomUUID().toString(), "delivery address");
        order.setOrderId(1L);

      when( orderLookUpService.findPaymentIncompleteOrder(checkOutReq.getOrderId())).thenReturn(order);

        CheckOutResponse checkOutResponse = orderService.checkout(checkOutReq , principal);
        ArgumentCaptor<PaymentRequestEvent> eventArgumentCaptor = ArgumentCaptor.forClass(PaymentRequestEvent.class);
        verify(paymentRequestEventProducer).publishPaymentRequestEvent(eventArgumentCaptor.capture());
        PaymentRequestEvent event = eventArgumentCaptor.getValue();



        assertEquals("payment initiated" , checkOutResponse.getMessage());
        assertEquals(PaymentStatus.PENDING , checkOutResponse.getPaymentStatus());
        assertEquals(1L, checkOutResponse.getOrderId());
        assertEquals(order.getTotalAmount() , event.getTotalAmount());
    }

    @Test
    void testGetOrderById(){

        when(dao.findByOrderId(1L)).thenReturn(Optional.of( order));

       Order dbOrder = orderService.getOrderById(1L);

       assertEquals(1L, dbOrder.getOrderId());
       assertEquals(order.getDeliveryAddress(),dbOrder.getDeliveryAddress());
    }

    @Test
    void testGetOrderByIdWithOrderNotFoundException(){

        when(dao.findByOrderId(1L)).thenReturn(Optional.empty());

        OrderNotFoundException orderNotFoundException = assertThrows(OrderNotFoundException.class , ()->{
           orderService.getOrderById(1L);
        });

    assertNotNull(orderNotFoundException);
     assertEquals("order id is not correct: 1", orderNotFoundException.getMessage());
    }

    @Test
    void testGetOrderByUserId(){

        when(dao.findByOrderIdAndUserId(1L, 1L)).thenReturn(Optional.of( order));

        Order dbOrder = orderService.getOrderByUserId(1L,1L);

        assertEquals(1L, dbOrder.getOrderId());
        assertEquals(order.getDeliveryAddress(),dbOrder.getDeliveryAddress());
    }

    @Test
    void testGetOrderByUserIdWithOrderNotFoundException(){

        when(dao.findByOrderIdAndUserId(1L, 1L)).thenReturn(Optional.empty());

        OrderNotFoundException orderNotFoundException =    assertThrows(OrderNotFoundException.class , ()->{
            orderService.getOrderByUserId(1L,1L);
        });
        assertNotNull(orderNotFoundException);
        assertEquals("order id is not correct", orderNotFoundException.getMessage());
    }

    @Test
    void testCancelOrder(){
        //Long orderId, String reason, LocalDateTime placedAt
        OrderCancellationRequest orderCancellationRequest = new OrderCancellationRequest(1L, "got defected product!", LocalDateTime.now());

        when(dao.findByIdWithItems(orderCancellationRequest.getOrderId())).thenReturn( Optional.of( order));

        ArgumentCaptor<NotificationEvent> notificationEventArgumentCaptor = ArgumentCaptor.forClass(NotificationEvent.class);
        ArgumentCaptor<ProductReleaseEvent> productReleaseEventArgumentCaptor = ArgumentCaptor.forClass(ProductReleaseEvent.class);

        OrderCancellationResponse orderCancellationResponse = orderService.cancelOrder(orderCancellationRequest );
        verify(notificationEventProducer).publishNotificationEvent(notificationEventArgumentCaptor.capture());
        verify(productReleaseEventProducer).publishProductReleaseEvent(productReleaseEventArgumentCaptor.capture());

     NotificationEvent notificationEvent=   notificationEventArgumentCaptor.getValue();
      ProductReleaseEvent productReleaseEvent = productReleaseEventArgumentCaptor.getValue();

      assertEquals("Order cancellation request has been placed successfully" , notificationEvent.getMessage());
      assertEquals(1L, productReleaseEvent.getOrderId());
      assertEquals(1L, orderCancellationResponse.getOrderId());
      assertEquals("cancellation request has been placed successfully" , orderCancellationResponse.getMessage());


    }

    @Test
    void testGetOrdersByUserId(){
        when( dao.findByUserId(principal.getUserId())).thenReturn(List.of(order));
        List<Order> orders = orderService.getOrdersByUserId(1L);
        assertEquals(1L, orders.get(0).getOrderId());
        assertEquals("delivery address", orders.get(0).getDeliveryAddress());
    }

    @Test
    void testGetOrderByIdWithItems(){
        when( dao.findByIdWithItems(principal.getUserId())).thenReturn( Optional.of(order));
        Order dbOrder = orderService.getOrderByIdWithItems(1L);
        assertEquals(1L, dbOrder.getOrderId());
        assertEquals("delivery address", dbOrder.getDeliveryAddress());
    }




}
