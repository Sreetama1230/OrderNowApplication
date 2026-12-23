package com.app.ratelimiter.unit.service;

import com.app.core.entity.filter.CheckRequest;
import com.app.core.entity.filter.CheckResponse;
import com.app.ratelimiter.service.RateLimitService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RateLimitServiceTest {

    @InjectMocks
    private RateLimitService rateLimitService;
    @Mock
    private  StringRedisTemplate redisTemplate;

    private CheckRequest request;

    @Test
    void testCheck(){

        request = new CheckRequest("key-1" , 10 , 5.0);
        when(redisTemplate.execute(any(),
                eq(List.of("tb:"+request.getKey())) ,
                eq(String.valueOf(request.getCapacity())) ,
                eq(String.valueOf(request.getRefillPerSecond())))).thenReturn(List.of(1L, 4L, 0L));

        CheckResponse checkResponse = rateLimitService.check(request);

        assertTrue(checkResponse.isAllowed());
        assertEquals(4L, checkResponse.getRemaining());
        assertEquals(0L, checkResponse.getRetryAfterSeconds());

    }

    @Test
    void testCheckWithIllegalStateException(){

        request = new CheckRequest("key-1" , 10 , 5.0);
        when(redisTemplate.execute(any(),
                eq(List.of("tb:"+request.getKey())) ,
                eq(String.valueOf(request.getCapacity())) ,
                eq(String.valueOf(request.getRefillPerSecond())))).thenReturn(List.of());

        IllegalStateException illegalStateException = assertThrows(IllegalStateException.class , ()->{
            rateLimitService.check(request);
        });


      assertNotNull(illegalStateException);
      assertEquals("Unexpected answer from Redis",illegalStateException.getMessage());

    }
}
