package com.app.product.unit.controller;

import com.app.product.controller.ProductController;
import com.app.product.dto.request.ProductDTO;
import com.app.product.dto.response.ProductSummary;
import com.app.product.jwt.dto.JwtUserPrincipal;
import com.app.product.jwt.filter.JwtAuthFilter;
import com.app.product.model.Product;
import com.app.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ProductControllerTest {

    @MockitoBean
    private ProductService productService;
    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MockMvc mockMvc;

    private JwtUserPrincipal jwtUserPrincipal;
    private Product  p;
    private ProductSummary ps;

    @BeforeEach
    void setUp(){
        jwtUserPrincipal = new JwtUserPrincipal(1L, "username-test");
        p = new Product();
        p.setBrandName("test-brand-name");
        p.setDescription("test-desc");
        p.setId(1L);
        p.setSeller(2L);
        p.setDiscount(new BigDecimal("2.00"));
        p.setName("test-product-name");
        p.setQuantity(3L);
        p.setMPR(new BigDecimal("20.00"));
        p.setDescription("test-description");
        ps = ProductSummary.convertToProductFromProductSummary(p);
    }

    @Test
    void testGetAvailableProduct() throws  Exception{

        when(productService.getAvailableProduct()).thenReturn(List.of(ps));
        mockMvc.perform(MockMvcRequestBuilders.get("/product/available").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));

    }

    @Test
    void testGetProductById() throws  Exception{
        when(productService.getById(anyLong())).thenReturn(p);
        mockMvc.perform(MockMvcRequestBuilders.get("/product/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void testAddProduct() throws Exception{
        jwtUserPrincipal = new JwtUserPrincipal(1L, "username-test");
        ProductDTO productDTO = new ProductDTO("test-product-name" , "test-brand-name", new BigDecimal("20.00") , 3L,
                new BigDecimal("2.00"), "test-description");


        when(productService.addProduct(any(ProductDTO.class) , any(JwtUserPrincipal.class))).thenReturn(p);
        String json = objectMapper.writeValueAsString(productDTO);
        System.out.println(json);
        mockMvc.perform(MockMvcRequestBuilders.post("/product").content(objectMapper.writeValueAsString(productDTO))
                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isCreated())
                .andDo(print())
                .andExpect(jsonPath("$.name").value("test-product-name"));

    }

    @Test
    void testAddProductImage() throws  Exception{

        MockMultipartFile multipartFile = new MockMultipartFile("multipartFile", "image.png", "image/png", new byte[]{1,2,3});
        p.setImage("image");
        p.setImageContentType("image/png");
        when(productService.addProductImage(  anyLong() ,any(JwtUserPrincipal.class), any(MockMultipartFile.class))).thenReturn(p);

        mockMvc.perform(MockMvcRequestBuilders.multipart("/product/1/image").file(multipartFile))
                .andExpect(status().isOk());

    }
}
