package com.app.ratelimiter.service;

import com.app.core.entity.filter.CheckRequest;
import com.app.core.entity.filter.CheckResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RateLimitService {

    private static final String TOKEN_BUCKET_SCRIPT=
            """
                   local key = KEYS[1]
                   local capacity = tonumber(ARGV[1])
                   local refill_per_sec = tonumber(ARGV[2])
                                    
                       local t = redis.call('TIME')
                       local now_ms = t[1] * 1000 + math.floor(t[2] / 1000)
                       
                   local data = redis.call('HMGET', key, 'tokens', 'ts')
                   local tokens = tonumber(data[1])
                   local ts = tonumber(data[2])
                   
                   if tokens == nil or ts == nil then
                     tokens = capacity
                     ts = now_ms
                   end
                   
                   local elapsed = math.max(0, now_ms - ts)
                   tokens = math.min(capacity, tokens + (elapsed / 1000.0) * 
                   refill_per_sec)
                   
                   local allowed = 0
                   local retry_after = 0
                   if tokens >= 1 then
                     tokens = tokens - 1
                     allowed = 1
                   else
                    retry_after = math.ceil((1-tokens) / refill_per_sec)
                    if retry_after < 1 then retry_after = 1 end
                   end
                   
                   redis.call('HSET',key,'tokens', tostring(tokens), 'ts', tostring(now_ms))
                   redis.call('EXPIRE', key, math.ceil(capacity / refill_per_sec) + 10)
                   
                   return {allowed , math.floor(tokens), retry_after}
                  """;

                private final StringRedisTemplate redisTemplate;
                private final DefaultRedisScript<List> script =
                        new DefaultRedisScript<>(TOKEN_BUCKET_SCRIPT, List.class);

                public RateLimitService(StringRedisTemplate redisTemplate){
                    this.redisTemplate=redisTemplate;
                }

                public CheckResponse check(CheckRequest request){
                    if(request.getKey() == null || request.getKey().isBlank() || request.getKey().length() > 200
                    || request.getCapacity() < 1 || request.getCapacity() > 10_000 || request.getRefillPerSecond() <= 0){
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Request");
                    }

                     List result = redisTemplate.execute(script,
                     List.of("tb:"+request.getKey()) , //KEYS[1]
                           String.valueOf(request.getCapacity()) , //ARGV[1]
                     String.valueOf(request.getRefillPerSecond()));; //ARGV[2]

                    if(result == null || result.size() < 3){
                        throw new IllegalStateException("Unexpected answer from Redis");
                    }

                    return new CheckResponse(((Number) result.get(0)).longValue() == 1
                    , ((Number) result.get(1)).longValue(),
                            ((Number) result.get(2)).longValue());
                }
}
