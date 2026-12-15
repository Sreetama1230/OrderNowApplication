package com.app.ai.controller;

import com.app.ai.jwt.JwtUserPrincipal;
import com.app.ai.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai/recommendation")
public class RecommendationController {

    @Autowired
    RecommendationService recommendationService;

    @GetMapping
    public ResponseEntity<String> recommend(@AuthenticationPrincipal JwtUserPrincipal jwtUserPrincipal,
                                            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization){

        return new ResponseEntity<>(recommendationService.recommend(jwtUserPrincipal.getUserId() , authorization) , HttpStatus.OK);
    }
}
