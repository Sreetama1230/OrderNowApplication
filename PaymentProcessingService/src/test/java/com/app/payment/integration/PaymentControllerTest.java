package com.app.payment.integration;

import com.app.core.entity.event.enums.AccountType;
import com.app.core.entity.event.enums.PaymentStatus;
import com.app.core.entity.event.enums.PaymentType;
import com.app.payment.dao.AccountRepository;
import com.app.payment.dao.PaymentRepository;
import com.app.payment.jwt.JwtAuthFilter;
import com.app.payment.jwt.JwtUserPrincipal;
import com.app.payment.model.Account;
import com.app.payment.model.Payment;
import com.app.payment.service.PaymentService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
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
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class PaymentControllerTest {



    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private AccountRepository accountRepository;


    private Payment payment;
    private Account account;
    private JwtUserPrincipal principal;
    private Authentication auth;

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
        payment.setUserId(1L);
        payment.setAccount(account);

        principal = new JwtUserPrincipal();
        principal.setUsername("username-test");
        principal.setUserId(1L);
        auth = new UsernamePasswordAuthenticationToken(principal, null, List.of(new SimpleGrantedAuthority("ROLE_BUYER")));
    }

    @Test
    void testGetPaymentByUserId() throws Exception {
        Account savedAccount = accountRepository.save(account);
        payment.setAccount(savedAccount);
        Payment savedPayment = paymentRepository.save(payment);
        mockMvc.perform(MockMvcRequestBuilders.get("/payment/user").contentType(MediaType.APPLICATION_JSON).with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].paymentId").value(savedPayment.getPaymentId()))
                .andExpect(jsonPath("$[0].orderId").value(savedPayment.getOrderId()));
    }

    @Test
    void testGetPaymentByUserIdAndOrderId() throws  Exception{
        Account savedAccount = accountRepository.save(account);
        payment.setAccount(savedAccount);
        Payment savedPayment = paymentRepository.save(payment);

        mockMvc.perform(MockMvcRequestBuilders.get("/payment/order/1").contentType(MediaType.APPLICATION_JSON).with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value(1L));
    }


    @Test
    void testGetPaymentById() throws  Exception{
        Account savedAccount = accountRepository.save(account);
        payment.setAccount(savedAccount);
        Payment savedPayment = paymentRepository.save(payment);

        mockMvc.perform(MockMvcRequestBuilders.get("/payment/id/"+savedPayment.getPaymentId()).contentType(MediaType.APPLICATION_JSON).with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(1L));
    }

    @Test
    void testGetPaymentByUniqueReferenceId() throws  Exception{
        String uniqueKey =UUID.randomUUID().toString();
        payment.setUniqueKey(uniqueKey);
        Account savedAccount = accountRepository.save(account);
        payment.setAccount(savedAccount);
        Payment savedPayment = paymentRepository.save(payment);
        mockMvc.perform(MockMvcRequestBuilders.get("/payment/reference/"+uniqueKey).contentType(MediaType.APPLICATION_JSON).with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(1L));
    }

}
