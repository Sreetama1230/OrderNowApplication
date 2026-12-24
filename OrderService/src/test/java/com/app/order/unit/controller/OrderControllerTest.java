package com.app.order.unit.controller;

import com.app.core.entity.event.enums.OrderStatus;
import com.app.core.entity.event.enums.PaymentStatus;
import com.app.core.entity.event.enums.PaymentType;
import com.app.order.controller.OrderController;
import com.app.order.dto.request.OrderCancellationRequest;
import com.app.order.dto.request.OrderCheckOutRequest;
import com.app.order.dto.request.OrderItemRequest;
import com.app.order.dto.request.OrderRequest;
import com.app.order.dto.response.CheckOutResponse;
import com.app.order.dto.response.OrderCancellationResponse;
import com.app.order.jwt.JwtAuthFilter;
import com.app.order.jwt.JwtUserPrincipal;
import com.app.order.model.Order;
import com.app.order.model.OrderItem;
import com.app.order.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
public class OrderControllerTest {
    @MockitoBean
    private  OrderService orderService;
    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvc mockMvc;

    OrderRequest orderRequest;
    private Order order;
    private   JwtUserPrincipal principal;
    List<OrderItem> orderItems;

    @BeforeEach
    void setUp(){
        principal = new JwtUserPrincipal();
        principal.setUsername("username-test");
        principal.setUserId(1L);
        orderRequest = new OrderRequest();
        List<OrderItemRequest> items = new ArrayList<>();
        items.add(new OrderItemRequest(1L, 10L));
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
        when(orderService.addToCartOrder(any(OrderRequest.class), any(JwtUserPrincipal.class))).thenReturn(order);
        mockMvc.perform(MockMvcRequestBuilders.post("/order/addtocart").content(objectMapper.writeValueAsString(orderRequest) )
                .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isCreated()).andExpect(jsonPath("$.userId").value(1L))
                .andExpect(jsonPath("$.orderStatus").value(OrderStatus.PAYMENT_PENDING.name()));
    }

    @Test
    void testCheckoutOrder() throws Exception {

        OrderCheckOutRequest orderCheckOutRequest = new OrderCheckOutRequest(1L, 1L, PaymentType.CASH_ON_DELIVERY);

        CheckOutResponse checkOutResponse = new CheckOutResponse(1L, PaymentStatus.PENDING, "test-payment", UUID.randomUUID().toString());

        when(orderService.checkout(any(OrderCheckOutRequest.class) , any(JwtUserPrincipal.class))).thenReturn(checkOutResponse);
        mockMvc.perform(MockMvcRequestBuilders.post("/order/checkout").content(objectMapper.
                writeValueAsString(orderCheckOutRequest)).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isAccepted()).andExpect(jsonPath("$.orderId").value(1L));

    }

    @Test
    void testGetById() throws Exception {
        order.setOrderId(1L);
        when(orderService.getOrderByUserId(anyLong() , anyLong())).thenReturn(order);

        mockMvc.perform(MockMvcRequestBuilders.get("/order/1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.orderId").value(1L)
                        ).andExpect(jsonPath("$.orderStatus").value(OrderStatus.PAYMENT_PENDING.name()));

    }

    @Test
    void testGetListOrdersById() throws Exception {
        order.setOrderId(1L);
        when(orderService.getOrdersByUserId(anyLong())).thenReturn(List.of(order));

        mockMvc.perform(MockMvcRequestBuilders.get("/order"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].orderId").value(1L)
                ).andExpect(jsonPath("$[0].orderStatus").value(OrderStatus.PAYMENT_PENDING.name()));
    }


    @Test
    void testCancelOrder() throws Exception {
        order.setOrderId(1L);
        OrderCancellationRequest orderCancellationRequest = new OrderCancellationRequest();
        orderCancellationRequest.setOrderId(1L);
        orderCancellationRequest.setPlacedAt(LocalDateTime.now());
        orderCancellationRequest.setReason("test reason");


        OrderCancellationResponse orderCancellationResponse = new OrderCancellationResponse();
        orderCancellationResponse.setMessage("cancellation request has been placed successfully");
        orderCancellationResponse.setOrderId(1L);
        orderCancellationResponse.setPlacedAt(LocalDateTime.now());

        when(orderService.cancelOrder(any(OrderCancellationRequest.class))).thenReturn(orderCancellationResponse);

        mockMvc.perform(MockMvcRequestBuilders.post("/order/cancel").content(objectMapper.writeValueAsString(orderCancellationRequest))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("cancellation request has been placed successfully")
                ).andExpect(jsonPath("$.orderId").value(1L));
    }


}
