package com.app.ai.service;

import com.app.ai.client.OrderClient;
import com.app.ai.client.PaymentClient;
import com.app.ai.client.ProductClient;
import com.app.ai.tool.OrderTool;
import com.app.ai.tool.PaymentTool;
import com.app.ai.tool.ProductTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private static final String SYSTEM_PROMPT = """
            
            You are the shopping assistant for an online ordering app. Keep answers short and friendly.
            For anything about orders or products, use the provided tools and never guess.
            If the question is not about shopping or user's orders, politely say you can not help with that.
            
            """;

    private final ChatClient chatClient;
    private final OrderClient orderClient;
    private final ProductClient productClient;
    private final PaymentClient paymentClient;

    public ChatService(ChatClient.Builder builder, OrderClient orderClient, ProductClient productClient, PaymentClient paymentClient) {

      ChatMemory chatMemory =
              MessageWindowChatMemory.builder().maxMessages(20).build();

        this.chatClient = builder.defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.
                        builder(chatMemory).build()).build();
        ;
        this.orderClient = orderClient;
        this.productClient = productClient;
        this.paymentClient=paymentClient;
    }

    public String chat(String userId, String authorization, String conversationId, String message)
    {
        String memoryKey = userId+":"+conversationId;
        String content= chatClient.prompt().user(message).tools(new OrderTool(authorization , orderClient) ,
                new ProductTool(authorization , productClient), new PaymentTool(authorization, paymentClient))
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID , memoryKey)).call().content();

        if(content == null || content.isEmpty()){
            return "Sorry, I could not come up with an answer.";
        }
        return content;

    }
}
