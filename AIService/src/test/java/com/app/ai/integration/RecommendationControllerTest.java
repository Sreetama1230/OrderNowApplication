package com.app.ai.integration;

import com.app.ai.client.OrderClient;
import com.app.ai.client.ProductClient;
import com.app.ai.dto.client.OrderDTO;
import com.app.ai.dto.client.OrderItemDTO;
import com.app.ai.dto.client.ProductDTO;
import com.app.ai.dto.client.ProductSummary;
import com.app.core.entity.event.enums.OrderStatus;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class RecommendationControllerTest {

    @Autowired
    MockMvc mockMvc;
    private final String SECRET = "5367566859703373367639792F423F452848284D6251655468576D5A71347437";
    @MockitoBean
    private OrderClient orderClient;
    @MockitoBean
    private ProductClient productClient;
    //ChatClient is a convenient layer on top of ChatModel.
    // ChatModel is where the actual call to the outside world is made, so in an integration test it is the boundary to fake.
    @MockitoBean
    private ChatModel chatModel;


    @Test
    void testRecommend() throws Exception {

        String token = generateToken("test-username", 1L, "BUYER");

        when(productClient.getAvailableProduct()).thenReturn(List.of(
                new ProductSummary(1L, "test-1", "brandName-1", 20L, new BigDecimal("2.0"), 2L,
                        BigDecimal.ZERO, new BigDecimal("2.0"), "desc-1")));

        OrderItemDTO item = new OrderItemDTO(1L, 2L, new BigDecimal("5.0"));
        OrderDTO order = new OrderDTO(1L, 2L, List.of(item), OrderStatus.PAYMENT_PENDING, new BigDecimal("25.5"),
                LocalDateTime.now(), UUID.randomUUID().toString(), LocalDateTime.now(), "deliveryAddress-test");
        when(orderClient.getMyOrders("Bearer " + token)).thenReturn(List.of(order));

        ProductDTO bought = new ProductDTO();
        bought.setName("product-test-name");
        when(productClient.getProductById(item.getProductId())).thenReturn(bought);

        when(chatModel.call(any(Prompt.class)))
                .thenReturn(new ChatResponse(List.of(new Generation(new AssistantMessage("AI Response")))));

        when(chatModel.getOptions()).thenReturn(ChatOptions.builder().build());

        mockMvc.perform( MockMvcRequestBuilders.get("/ai/recommendation").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("AI Response"));

        ArgumentCaptor<Prompt> prompt = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel).call(prompt.capture());
        assertTrue(prompt.getValue().getContents().contains("test-1"));
        assertTrue(prompt.getValue().getContents().contains("product-test-name"));
    }

    private String generateToken(String username, long userId, String... roles) {
        return Jwts.builder().setSubject(username).claim("userId", userId).claim("roles", List.of(roles))
                .setExpiration(new Date(System.currentTimeMillis() + 3_600_000))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8))).compact();
    }

}
