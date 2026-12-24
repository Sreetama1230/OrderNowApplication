package com.app.payment.unit.controller;

import com.app.core.entity.event.enums.AccountType;
import com.app.core.entity.event.enums.PaymentStatus;
import com.app.core.entity.event.enums.PaymentType;
import com.app.payment.controller.PaymentController;
import com.app.payment.jwt.JwtAuthFilter;
import com.app.payment.jwt.JwtUserPrincipal;
import com.app.payment.model.Account;
import com.app.payment.model.Payment;
import com.app.payment.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentController.class)
@AutoConfigureMockMvc(addFilters = false)
public class PaymentControllerTest {

    @MockitoBean
    private PaymentService paymentService;
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;


    private Payment payment;
    private Account account;
    private JwtUserPrincipal principal;
    @BeforeEach
    void setUp(){
        payment= new Payment();
        account = new Account(AccountType.SAVINGS , new BigDecimal("120.00"),1L,"account-name");
        payment.setPaymentType(PaymentType.UPI);
        payment.setOrderId(1L);
        payment.setAmount(new BigDecimal("650"));
        payment.setUniqueKey(UUID.randomUUID().toString());
        payment.setCreatedAt(LocalDateTime.now());
        payment.setPaymentDetails("payment details");
        payment.setStatus(PaymentStatus.PENDING);
        payment.setPaymentId(1L);
        payment.setUserId(1L);
        payment.setAccount(account);

        principal = new JwtUserPrincipal();
        principal.setUsername("username-test");
        principal.setUserId(1L);
    }

    @Test
    void testGetPaymentByUserId() throws Exception {
        when(paymentService.getPaymentByUserId(anyLong())).thenReturn(List.of(payment));

        mockMvc.perform(MockMvcRequestBuilders.get("/payment/user").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value(1L));
    }

    @Test
    void testGetPaymentByUserIdAndOrderId() throws  Exception{
        when(paymentService.getPaymentByUserIdAndOrderId(anyLong(), anyLong())).thenReturn(List.of(payment));
        mockMvc.perform(MockMvcRequestBuilders.get("/payment/order/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value(1L));
    }


    @Test
    void testGetPaymentById() throws  Exception{
        when(paymentService.getPaymentById(anyLong(), anyLong())).thenReturn(payment);
        mockMvc.perform(MockMvcRequestBuilders.get("/payment/id/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(1L));
    }

    @Test
    void testGetPaymentByUniqueReferenceId() throws  Exception{
        payment.setUniqueKey(UUID.randomUUID().toString());

        when(paymentService.getPaymentByUniqueId(anyString(), anyLong())).thenReturn(payment);
        mockMvc.perform(MockMvcRequestBuilders.get("/payment/reference/"+payment.getUniqueKey()).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(1L));
    }



}
