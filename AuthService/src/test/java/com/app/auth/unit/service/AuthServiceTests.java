package com.app.auth.unit.service;

import com.app.auth.customuserdetails.CustomUserDetails;
import com.app.auth.dao.UserDao;
import com.app.auth.dto.request.AuthRequest;
import com.app.auth.entities.ROLE;
import com.app.auth.entities.User;
import com.app.auth.jwt.JwtUtils;
import com.app.auth.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class AuthServiceTests {

    @Mock
    private  AuthenticationManager authenticationManager;
    @Mock
    private  JwtUtils jwtUtils;
    @Mock
    private  UserDao userDao;
    @Mock
    private  PasswordEncoder passwordEncoder;
    @Mock
    private Authentication authentication;
    @Mock
    private CustomUserDetails customUserDetails;


    @InjectMocks
    private AuthService authService;

    User user = new User();
    AuthRequest authRequest = new AuthRequest();
    @BeforeEach
    void setUp(){

        user.setEmail("user@gmail.com");
        user.setPassword("password1");
        user.setName("user");
        user.setMobileNumber("9321562872");
        user.setRole(ROLE.BUYER);
    }
    @Test
    public void testRegister(){
        user.setId(1L);
        when(passwordEncoder.encode("password1")).thenReturn("encoded-password");

        when(userDao.save(any(User.class))).thenReturn(user);
        User newUser = authService.register(user);
        assertEquals(user.getEmail() , newUser.getEmail());
        assertEquals(user.getId() , newUser.getId());
        assertEquals("encoded-password", user.getPassword());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userDao).save(captor.capture());
       User passedToSave = captor.getValue();
       assertEquals("encoded-password", passedToSave.getPassword());

    }

    @Test
    public void testLogin(){
            authRequest.setUsername("auth-username");
            authRequest.setPassword("auth-password");

            when(authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequest.getUsername() ,
                    authRequest.getPassword()))).thenReturn(authentication);
            when(authentication.getPrincipal()).thenReturn(customUserDetails);
            when((jwtUtils.generateToken(customUserDetails))).thenReturn("jwt-token");

            String jwtAuth =   authService.login(authRequest);

            assertEquals( "jwt-token", jwtAuth);


            ArgumentCaptor<Authentication> captor = ArgumentCaptor.forClass(Authentication.class);
            verify(authenticationManager).authenticate(captor.capture());
            assertEquals("auth-username", captor.getValue().getPrincipal());

    }
}
