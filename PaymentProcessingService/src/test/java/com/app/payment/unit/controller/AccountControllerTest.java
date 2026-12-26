package com.app.payment.unit.controller;

import com.app.core.entity.event.enums.AccountType;
import com.app.payment.controller.AccountController;
import com.app.payment.dto.AccountRequest;
import com.app.payment.jwt.JwtAuthFilter;
import com.app.payment.jwt.JwtUserPrincipal;
import com.app.payment.model.Account;
import com.app.payment.service.AccountService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AccountControllerTest {

    @MockitoBean
    private AccountService accountService;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

    @Autowired
    private ObjectMapper objectMapper;

    private Account account;
    private AccountRequest accountRequest;
    private JwtUserPrincipal principal;

    @BeforeEach
    void setUp(){
        principal = new JwtUserPrincipal();
        principal.setUsername("username-test");
        principal.setUserId(1L);

        accountRequest = new AccountRequest();
        accountRequest.setAccountType(AccountType.SAVINGS);
        accountRequest.setName("test-account-name");
        accountRequest.setAmount(new BigDecimal("1234"));

        account = AccountRequest.convertToAccount(accountRequest);
        account.setAccountId(1L);
    }
    @Test
    void testCreateAccount() throws Exception {
      when(accountService.createAccount(any(AccountRequest.class) , any(JwtUserPrincipal.class))).thenReturn(account);
      mockMvc.perform(MockMvcRequestBuilders.post("/account").content(objectMapper.writeValueAsString(accountRequest))
              .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isCreated()).andExpect(jsonPath("$.accountId").value(1L));
    }

    @Test
    void testGetByIdAccount() throws Exception{
        account.setAccountId(1L);
        when(accountService.getByAccountIdAndUserId(anyLong(), anyLong())).thenReturn(account);
        mockMvc.perform(MockMvcRequestBuilders.get("/account/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()).andExpect(jsonPath("$.amount").value("1234"));
    }


}
