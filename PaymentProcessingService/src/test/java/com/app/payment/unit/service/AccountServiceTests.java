package com.app.payment.unit.service;

import com.app.core.entity.event.enums.AccountType;
import com.app.payment.dao.AccountRepository;
import com.app.payment.dto.AccountRequest;
import com.app.payment.exception.AccountNotFoundException;
import com.app.payment.jwt.JwtUserPrincipal;
import com.app.payment.model.Account;
import com.app.payment.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.math.BigDecimal;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTests {

    @Mock
    private  AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private AccountRequest accountRequest;
    private JwtUserPrincipal principal;
    private Account account;

    @BeforeEach
    void setUp(){
        principal = new JwtUserPrincipal(1L, "username-test");
        accountRequest = new AccountRequest("account-name" , new BigDecimal("34.50") , AccountType.SAVINGS);
        //AccountType accountType, BigDecimal amount, long userId, String name
        account = new Account(AccountType.SAVINGS , new BigDecimal("20.00"),1L,"account-name");
    }

    @Test
    void testCreateAccount(){
        when(accountRepository.save(any(Account.class))).thenReturn(account);
       Account createdAccount = accountService.createAccount(  accountRequest , principal);
       assertEquals(AccountType.SAVINGS , createdAccount.getAccountType());
       assertEquals(account.getUserId(), createdAccount.getUserId());
       assertEquals(account.getName() , createdAccount.getName());
       assertEquals(account.getAccountId() , createdAccount.getAccountId());

    }

    @Test
void testGetByAccountIdAndUserId(){
        when(accountRepository.findByAccountIdAndUserId(1L, 1L)).thenReturn(Optional.of(account));
       Account dbAccount = accountService.getByAccountIdAndUserId(1L , 1L);
       assertEquals(1L , dbAccount.getUserId());
       assertEquals(AccountType.SAVINGS , dbAccount.getAccountType());
       assertEquals("account-name" ,dbAccount.getName());
}


@Test
void testGetByAccountIdAndUserIdWithAccountNotFoundException(){
    when(accountRepository.findByAccountIdAndUserId(1L, 1L)).thenReturn(Optional.empty());
    AccountNotFoundException accountNotFoundException= assertThrows(AccountNotFoundException.class , ()->{
        accountService.getByAccountIdAndUserId(1L , 1L);
    });
    assertNotNull(accountNotFoundException);
    assertEquals("Invalid account id!" , accountNotFoundException.getMessage());

}

}
