package com.app.ai.unit.service;

import com.app.ai.client.OrderClient;
import com.app.ai.client.PaymentClient;
import com.app.ai.client.ProductClient;
import com.app.ai.service.ChatService;
import com.app.ai.tool.OrderTool;
import com.app.ai.tool.PaymentTool;
import com.app.ai.tool.ProductTool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ChatServiceTests {

    @Mock
    private  ChatClient chatClient;
    @Mock
    private  OrderClient orderClient;
    @Mock
    private  ProductClient productClient;
    @Mock
    private  PaymentClient paymentClient;

    @Mock(answer = Answers.RETURNS_SELF)
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock(answer = Answers.RETURNS_SELF)
    private ChatClient.Builder builder;

    @Mock
    private ChatClient.CallResponseSpec callSpec;

    private ChatService chatService;

    @BeforeEach
    void setUp(){
        when(builder.build()).thenReturn(chatClient);
        chatService = new ChatService(builder , orderClient, productClient, paymentClient);

    }

    @Test
    void testChat(){

     when(chatClient.prompt()).thenReturn(requestSpec);
     when(requestSpec.call()).thenReturn(callSpec);
     when(callSpec.content()).thenReturn("AI Chat Response");

        String reply =  chatService.chat("1", "Bearer abc", UUID.randomUUID().toString(), "message-1");

        assertEquals("AI Chat Response",reply);
    }
}
