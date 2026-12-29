package com.app.payment.integration;

import com.app.core.entity.event.enums.AccountType;
import com.app.payment.dao.AccountRepository;
import com.app.payment.dto.AccountRequest;
import com.app.payment.jwt.JwtUserPrincipal;
import com.app.payment.model.Account;
import com.jayway.jsonpath.JsonPath;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class AccountControllerTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private  AccountRepository accountRepository;

    private Account account;
    private AccountRequest accountRequest;
    private JwtUserPrincipal principal;
    private Authentication auth;

    @BeforeEach
    void setUp(){
        principal = new JwtUserPrincipal();
        principal.setUsername("username-test");
        principal.setUserId(1L);
        auth = new UsernamePasswordAuthenticationToken(principal, null, List.of( new SimpleGrantedAuthority("ROLE_BUYER")));

        accountRequest = new AccountRequest();
        accountRequest.setAccountType(AccountType.SAVINGS);
        accountRequest.setName("test-account-name");
        accountRequest.setAmount(new BigDecimal("1234"));

        account = AccountRequest.convertToAccount(accountRequest);
        account.setUserId(principal.getUserId());
    }

    @Test
    void testCreateAccount() throws Exception {

   MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/account").content(objectMapper.writeValueAsString(accountRequest))
                .contentType(MediaType.APPLICATION_JSON).with(authentication(auth)).with(csrf())).andExpect(status().isCreated()).andReturn();
   String accountId = JsonPath.read(result.getResponse().getContentAsString(), "$.accountId").toString();
   assertNotNull(accountId);

    }

    @Test
    void testGetByIdAccount() throws Exception{
      Account savedAccount =  accountRepository.save(account);

        mockMvc.perform(MockMvcRequestBuilders.get("/account/"+savedAccount.getAccountId())
                        .contentType(MediaType.APPLICATION_JSON).with(authentication(auth)).with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.amount").value("1234"));
    }



}
