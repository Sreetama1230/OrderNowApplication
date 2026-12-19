package com.app.ratelimiter.controller;


import com.app.core.entity.filter.CheckRequest;
import com.app.core.entity.filter.CheckResponse;
import com.app.ratelimiter.service.RateLimitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ratelimit")
public class RateLimitController {

    @Autowired
    private RateLimitService rateLimitService;

    @PostMapping("/check")
    public ResponseEntity<CheckResponse> check(@RequestBody CheckRequest request){
        return new ResponseEntity<>( rateLimitService.check(request) ,
                HttpStatus.CREATED);
    }
}
