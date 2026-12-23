package com.app.order.unit.test;

import com.app.core.entity.event.enums.OrderStatus;
import com.app.order.client.ProductClient;
import com.app.order.dto.request.OrderItemRequest;
import com.app.order.dto.request.OrderRequest;
import com.app.order.dto.response.ProductDTO;
import com.app.order.exception.OrderNotFoundException;
import com.app.order.jwt.JwtUserPrincipal;
import com.app.order.model.Order;
import com.app.order.model.OrderItem;
import com.app.order.service.OrderLookUpService;
import com.app.order.service.dao.OrderDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class OrderLookUpServiceTests {


    @Mock
    private OrderDao dao;

    @InjectMocks
    private OrderLookUpService orderService;

    private OrderRequest orderRequest;
    private ProductDTO productDTO;
    private Order order;
    private JwtUserPrincipal principal;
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
    void testFindPaymentIncompleteOrder(){

        when(dao.findPaymentIncompleteOrder(1L)).thenReturn(Optional.of(order));

          Order dbOrder =  orderService.findPaymentIncompleteOrder(1L);

          assertEquals(order.getOrderId() , dbOrder.getOrderId());
          assertEquals(order.getDeliveryAddress() , dbOrder.getDeliveryAddress());

    }

    @Test
    void testFindPaymentIncompleteOrderWithOrderNotFoundException(){

        when(dao.findPaymentIncompleteOrder(1L)).thenReturn(Optional.empty());

        OrderNotFoundException orderNotFoundException = assertThrows(OrderNotFoundException.class , ()->{
            orderService.findPaymentIncompleteOrder(1L);
        });
    assertNotNull(orderNotFoundException);
    assertEquals("order id is not correct: 1", orderNotFoundException.getMessage());

    }



}
