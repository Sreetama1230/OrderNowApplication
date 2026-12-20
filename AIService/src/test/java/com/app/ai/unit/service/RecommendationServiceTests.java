package com.app.ai.unit.service;

import com.app.ai.client.OrderClient;
import com.app.ai.client.ProductClient;
import com.app.ai.dto.client.OrderDTO;
import com.app.ai.dto.client.OrderItemDTO;
import com.app.ai.dto.client.ProductDTO;
import com.app.ai.dto.client.ProductSummary;
import com.app.ai.service.RecommendationService;
import com.app.core.entity.event.enums.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RecommendationServiceTests {


   @Mock
    private  ChatClient.Builder builder;
    @Mock
    private  OrderClient orderClient;
    @Mock
    private  ProductClient productClient;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private ChatClient chatClient;


    private RecommendationService service;


    @BeforeEach
    public void setUp(){
       when(builder.build()).thenReturn(chatClient);
       service = new RecommendationService(builder , orderClient,productClient);
    }

    @Test
    public void testRecommend(){
        List<ProductSummary> productSummaryList = new ArrayList<>();
        productSummaryList.add(new ProductSummary(1L , "test-1","brandName-1",20L,new BigDecimal("2.0"), 2L,
                BigDecimal.ZERO, new BigDecimal("2.0"), "desc-1"));
        when( productClient.getAvailableProduct()).thenReturn(productSummaryList);

        List<OrderItemDTO> orderItemDTOS = new ArrayList<>();
        orderItemDTOS.add(new OrderItemDTO(1L, 2L, new BigDecimal("5.0")));

        List<OrderDTO> orderDTOList = new ArrayList<>();
        orderDTOList.add(new OrderDTO(1L, 2L,
                orderItemDTOS, OrderStatus.PAYMENT_PENDING, new BigDecimal("25.5"), LocalDateTime.now(),
                UUID.randomUUID().toString(),LocalDateTime.now(),"deliveryAddress-test"));
        when(orderClient.getMyOrders("Bearer abc")).thenReturn(orderDTOList);
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("product-test-name");
        when(productClient.getProductById(orderItemDTOS.getFirst().getProductId())).thenReturn(productDTO);
        when(chatClient.prompt().system(anyString()).call().content()).thenReturn("AI Response");
      String resp =  service.recommend("Bearer abc");
        assertEquals("AI Response", resp);


    }
}
