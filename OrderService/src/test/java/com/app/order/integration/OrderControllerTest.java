package com.app.order.integration;

import com.app.core.entity.event.NotificationEvent;
import com.app.core.entity.event.PaymentRequestEvent;
import com.app.core.entity.event.ProductReleaseEvent;
import com.app.core.entity.event.enums.OrderStatus;
import com.app.core.entity.event.enums.PaymentStatus;
import com.app.core.entity.event.enums.PaymentType;
import com.app.order.client.ProductClient;
import com.app.order.controller.OrderController;
import com.app.order.dto.request.OrderCancellationRequest;
import com.app.order.dto.request.OrderCheckOutRequest;
import com.app.order.dto.request.OrderItemRequest;
import com.app.order.dto.request.OrderRequest;
import com.app.order.dto.response.CheckOutResponse;
import com.app.order.dto.response.OrderCancellationResponse;
import com.app.order.dto.response.ProductDTO;
import com.app.order.jwt.JwtAuthFilter;
import com.app.order.jwt.JwtUserPrincipal;
import com.app.order.kafka.producer.NotificationEventProducer;
import com.app.order.kafka.producer.PaymentRequestEventProducer;
import com.app.order.kafka.producer.ProductReleaseEventProducer;
import com.app.order.model.Order;
import com.app.order.model.OrderItem;
import com.app.order.service.OrderLookUpService;
import com.app.order.service.OrderService;
import com.app.order.service.dao.OrderDao;
import com.jayway.jsonpath.JsonPath;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class OrderControllerTest {


    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderDao dao;

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private OrderLookUpService orderLookUpService;

    @MockitoBean
    private NotificationEventProducer notificationEventProducer;

    @MockitoBean
    private PaymentRequestEventProducer paymentRequestEventProducer;

    @MockitoBean
    private ProductReleaseEventProducer productReleaseEventProducer;

    @MockitoBean
    private ProductClient productClient;

    OrderRequest orderRequest;
    private Order order;
    private JwtUserPrincipal principal;
    List<OrderItem> orderItems;
    Authentication auth;



    @BeforeEach
    void setUp(){

        principal = new JwtUserPrincipal();
        principal.setUsername("username-test");
        principal.setUserId(1L);
        auth = new UsernamePasswordAuthenticationToken(principal , null ,List.of(  new  SimpleGrantedAuthority("ROLE_BUYER")));

        orderRequest = new OrderRequest();
        List<OrderItemRequest> items = new ArrayList<>();
        items.add(new OrderItemRequest(1L, 1L));
        orderRequest = new OrderRequest();
        orderRequest.setDeliveryAddress("delivery address");
        orderRequest.setItems(items);
        orderItems  = new ArrayList<>();

        orderItems.add(new OrderItem(1L , 1L, new BigDecimal("2.5")));

        order = new Order(1L, orderItems , OrderStatus.PAYMENT_PENDING , new BigDecimal("2.5") ,
                LocalDateTime.now() , LocalDateTime.now().plusDays(7), UUID.randomUUID().toString(), "delivery address");


    }

        @Test
        void testPlaceOrder() throws Exception {
            ProductDTO productDTO = new ProductDTO();
            productDTO.setPriceAfterDiscount(new BigDecimal("20.00"));
            productDTO.setSeller(1L);
            productDTO.setQuantity(1L);
            productDTO.setBrandName("test-brandname");
            productDTO.setName("test-name");

            when(orderLookUpService.getProductById(anyLong())).thenReturn(productDTO);

       MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/order/addtocart")
                            .with(authentication(auth)).with(csrf())
                            .content(objectMapper.writeValueAsString(orderRequest) )
                            .contentType(MediaType.APPLICATION_JSON)
                    )
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.userId").value(1L))
                    .andExpect(jsonPath("$.orderStatus").value(OrderStatus.PAYMENT_PENDING.name())).andReturn();

            String orderId =  JsonPath
                    .read(result.getResponse().getContentAsString()
                            ,"$.orderId").toString();

            ArgumentCaptor<NotificationEvent> captor = ArgumentCaptor.forClass(NotificationEvent.class);
            verify(notificationEventProducer).publishNotificationEvent(captor.capture());
            NotificationEvent event = captor.getValue();

            assertNotNull(orderId);
            assertEquals(orderId, event.getTransactionId().toString());
        }

    @Test
    void testCheckoutOrder() throws Exception {


        OrderCheckOutRequest orderCheckOutRequest = new OrderCheckOutRequest(1L, 1L, PaymentType.CASH_ON_DELIVERY);
        when(orderLookUpService.findPaymentIncompleteOrder(orderCheckOutRequest.getOrderId())).thenReturn(order);

        MvcResult mvcResult=mockMvc.perform(MockMvcRequestBuilders.post("/order/checkout").content(objectMapper.
                        writeValueAsString(orderCheckOutRequest)).contentType(MediaType.APPLICATION_JSON)
                        .with(authentication((auth))).with(csrf())
                )
                .andExpect(status().isAccepted()).andExpect(jsonPath("$.message").value("payment initiated")).andReturn();

        String orderId= JsonPath.read(mvcResult.getResponse().getContentAsString(), "$.orderId").toString();
        ArgumentCaptor<PaymentRequestEvent> captor = ArgumentCaptor.forClass(PaymentRequestEvent.class);
        verify(paymentRequestEventProducer).publishPaymentRequestEvent(captor.capture());
        PaymentRequestEvent event = captor.getValue();
        assertEquals(orderId , event.getOrderId()+"");

    }

    @Test
    void testGetById() throws Exception {

        Order savedOrder = dao.save(order);
        mockMvc.perform(MockMvcRequestBuilders.get("/order/"+savedOrder.getOrderId()).with(authentication(auth)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.orderId").value(savedOrder.getOrderId())
                ).andExpect(jsonPath("$.orderStatus").value(OrderStatus.PAYMENT_PENDING.name()));

    }

    @Test
    void testGetListOrdersById() throws Exception {
        Order savedOrder = dao.save(order);
        mockMvc.perform(MockMvcRequestBuilders.get("/order").with(authentication(auth)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].orderId").value(savedOrder.getOrderId())
                ).andExpect(jsonPath("$[0].orderStatus").value(OrderStatus.PAYMENT_PENDING.name()));
    }


    @Test
    void testCancelOrder() throws Exception {
        Order savedOrder = dao.save(order);
        OrderCancellationRequest orderCancellationRequest = new OrderCancellationRequest();
        orderCancellationRequest.setOrderId(savedOrder.getOrderId());
        orderCancellationRequest.setPlacedAt(LocalDateTime.now());
        orderCancellationRequest.setReason("test reason");

        mockMvc.perform(MockMvcRequestBuilders.post("/order/cancel").content(objectMapper.writeValueAsString(orderCancellationRequest)
                                ).with(authentication(auth)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("cancellation request has been placed successfully")
                ).andExpect(jsonPath("$.orderId").value(savedOrder.getOrderId()));

        ArgumentCaptor<NotificationEvent> notificationEventArgumentCaptor = ArgumentCaptor.forClass(NotificationEvent.class);
        ArgumentCaptor<ProductReleaseEvent> productReleaseEventArgumentCaptor = ArgumentCaptor.forClass(ProductReleaseEvent.class);

        verify(notificationEventProducer).publishNotificationEvent(notificationEventArgumentCaptor.capture());
        verify(productReleaseEventProducer).publishProductReleaseEvent(productReleaseEventArgumentCaptor.capture());

        NotificationEvent notificationEvent=   notificationEventArgumentCaptor.getValue();
        ProductReleaseEvent productReleaseEvent = productReleaseEventArgumentCaptor.getValue();
        assertEquals("Order cancellation request has been placed successfully",  notificationEvent.getMessage());
        assertEquals(savedOrder.getOrderId() , productReleaseEvent.getOrderId());

    }


}
