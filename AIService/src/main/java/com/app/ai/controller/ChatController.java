package com.app.ai.controller;

import com.app.ai.dto.ChatRequest;
import com.app.ai.dto.ChatResponse;
import com.app.ai.jwt.JwtUserPrincipal;
import com.app.ai.service.ChatService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/ai/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request ,
                                            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                                            @AuthenticationPrincipal JwtUserPrincipal jwtUserPrincipal){

       String conversationId = request.getConversationId() == null
               || request.getConversationId().isBlank()?
               UUID.randomUUID().toString() : request.getConversationId();

       String reply = chatService.chat(String.valueOf(jwtUserPrincipal.getUserId()) , authorization , conversationId , request.getMessage());

       return  new ResponseEntity<>(new ChatResponse(conversationId , reply) , HttpStatus.OK);

    }

}
