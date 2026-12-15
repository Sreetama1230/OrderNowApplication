package com.app.ai.service;

import com.app.ai.client.OrderClient;
import com.app.ai.client.ProductClient;
import com.app.ai.dto.client.OrderDTO;
import com.app.ai.dto.client.ProductSummary;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private static final String SYSTEM_PROMPT = """
            
            You are the shopping assistant for an online ordering app. Your main task is to give the recommendations based the order history and available products.
            Keep answers short and friendly.
            For anything about orders or products, use the provided tools and never guess.
            If the question is not about shopping or user's orders, politely say you can not help with that.
            
            """;

    private final ChatClient chatClient;
    private final OrderClient orderClient;
    private final ProductClient productClient;

    public RecommendationService(ChatClient.Builder builder, OrderClient orderClient, ProductClient productClient) {

        this.chatClient = builder.build();
        this.orderClient = orderClient;
        this.productClient = productClient;
    }

    public String   recommend(long userId, String authorization)
    {
      String availableProducts=  productClient.getAvailableProduct().stream().map(ProductSummary::getName).collect(Collectors.joining(","));
      List<OrderDTO> orderDTOList =  orderClient.getMyOrders(authorization);
      StringBuilder orderItem= new StringBuilder();
      for(OrderDTO orderDTO : orderDTOList){
       orderItem.append(
               orderDTO.getItems().stream().map(item -> productClient.getProductById(item.getProductId()).getName())
                       .collect(Collectors.joining(","))
       );

      }

      String updatedPrompt = SYSTEM_PROMPT +  "These are the available products: "+availableProducts+ "These are the items user has brought: "+orderItem;

     return   chatClient.prompt().system(updatedPrompt).call().content();

    }

}
