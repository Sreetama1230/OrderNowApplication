package com.app.product.integration;


import com.app.core.entity.event.NotificationEvent;
import com.app.core.entity.event.OrderEvent;
import com.app.core.entity.event.OrderItemEvent;
import com.app.product.dto.request.ProductDTO;
import com.app.product.jwt.dto.JwtUserPrincipal;
import com.app.product.kafka.service.producer.NotificationEventProducer;
import com.app.product.model.Product;
import com.app.product.repo.ProductDao;
import com.jayway.jsonpath.JsonPath;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class ProductController {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ProductDao dao;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    NotificationEventProducer notificationEventProducer;

    private JwtUserPrincipal jwtUserPrincipal;
    private ProductDTO productDTO;
    private Product p;
    private OrderEvent orderEvent;
    private  Authentication auth;

    @BeforeEach
    void setUp(){

        jwtUserPrincipal = new JwtUserPrincipal(1L, "username-test");
        auth = new UsernamePasswordAuthenticationToken(jwtUserPrincipal , null ,List.of(  new SimpleGrantedAuthority("ROLE_SELLER")));

        productDTO = new ProductDTO("product-name" , "brand-name", new BigDecimal("20.00") , 20L,
                new BigDecimal("10.00"), "description");
        p = new Product();
        p.setBrandName(productDTO.getBrandName());
        p.setDescription(productDTO.getDescription());
        p.setSeller(2L);
        p.setDiscount(productDTO.getDiscount());
        p.setName(productDTO.getName());
        p.setQuantity(productDTO.getQuantity());
        p.setMPR(productDTO.getMPR());

        List<OrderItemEvent> orderItemEventList = new ArrayList<>();
        orderItemEventList.add(new OrderItemEvent(1L, 1L, new BigDecimal("5.0")));
        orderEvent = new OrderEvent();
        orderEvent.setOrderId(1L);
        orderEvent.setTotalAmount(new BigDecimal("10.00"));
        orderEvent.setUserId(1L);
        orderEvent.setItems(orderItemEventList);

    }

    @Test
    void testGetAvailableProduct() throws Exception{
       Product saveProduct = dao.save(p);

        mockMvc.perform(MockMvcRequestBuilders.get("/product/available").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(saveProduct.getId()));

    }

    @Test
    void testGetProductById() throws Exception{
        Product saveProduct = dao.save(p);
        mockMvc.perform(MockMvcRequestBuilders.get("/product/"+saveProduct.getId()).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saveProduct.getId()));
    }

    @Test
    void testAddProduct() throws  Exception{

        jwtUserPrincipal = new JwtUserPrincipal(1L, "username-test");
        ProductDTO productDTO = new ProductDTO("test-product-name" , "test-brand-name", new BigDecimal("20.00") , 3L,
                new BigDecimal("2.00"), "test-description");

        String json = objectMapper.writeValueAsString(productDTO);
        System.out.println(json);
   MvcResult result= mockMvc.perform(MockMvcRequestBuilders.post("/product").content(objectMapper.writeValueAsString(productDTO))
                        .contentType(MediaType.APPLICATION_JSON).with(authentication(auth)).with(csrf())

                ).andExpect(status().isCreated())
                .andDo(print())
                .andExpect(jsonPath("$.name").value("test-product-name")).andReturn();
   String productId = JsonPath.read(result.getResponse().getContentAsString(), "$.id").toString();

        ArgumentCaptor<NotificationEvent> captor = ArgumentCaptor.forClass(NotificationEvent.class);
        verify(notificationEventProducer).publishNotificationEvent(captor.capture());
        NotificationEvent event = captor.getValue();
        assertEquals("Product id "+productId+" is added successfully", event.getMessage());


    }

    @Test
    void testAddProductImage() throws  Exception{
        MockMultipartFile multipartFile = new MockMultipartFile("multipartFile", "image.png", "image/png", new byte[]{1,2,3});
        p.setImage("image");
        p.setImageContentType("image/png");
        Product dbProduct = dao.save(p);
        mockMvc.perform(MockMvcRequestBuilders.multipart("/product/"+dbProduct.getId()+"/image").file(multipartFile).with(authentication(auth)).with(csrf()))
                .andExpect(status().isOk());
    }
}
