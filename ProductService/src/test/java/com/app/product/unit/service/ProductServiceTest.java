package com.app.product.unit.service;

import com.app.core.entity.event.NotificationEvent;
import com.app.core.entity.event.OrderEvent;
import com.app.core.entity.event.OrderItemEvent;
import com.app.product.dto.request.ProductDTO;
import com.app.product.dto.response.ProductSummary;
import com.app.product.exception.InsufficientQuantityException;
import com.app.product.exception.ProductNotFoundException;
import com.app.product.jwt.dto.JwtUserPrincipal;
import com.app.product.kafka.service.producer.NotificationEventProducer;
import com.app.product.model.Product;
import com.app.product.repo.ProductDao;
import com.app.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductDao productDao;

    @Mock
    private NotificationEventProducer notificationEventProducer;

    @InjectMocks
    private ProductService productService;

    private JwtUserPrincipal jwtUserPrincipal;
    private ProductDTO productDTO;
    private Product  p;
    private OrderEvent orderEvent;
    @BeforeEach
    void setUp(){


        jwtUserPrincipal = new JwtUserPrincipal(1L, "username-test");
        productDTO = new ProductDTO("product-name" , "brand-name", new BigDecimal("20.00") , 2L,
                new BigDecimal("10.00"), "description");
        p = new Product();
        p.setBrandName(productDTO.getBrandName());
        p.setDescription(productDTO.getDescription());
        p.setId(1L);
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
  void  testAddProduct() throws IOException {


        when(productDao.findByNameAndBrandNameAndSellerAndPriceAfterDiscount(eq(productDTO.getName()) , eq(productDTO.getBrandName()),eq(jwtUserPrincipal.getUserId()),  any(BigDecimal.class)))
                .thenReturn(Optional.of(p));
        when(productDao.save(any(Product.class))).thenReturn(p);

        Product newProduct =  productService.addProduct(productDTO , jwtUserPrincipal);

        ArgumentCaptor<NotificationEvent> captor = ArgumentCaptor.forClass(NotificationEvent.class);
        verify(notificationEventProducer).publishNotificationEvent(captor.capture());
       NotificationEvent event= captor.getValue();
       assertNotNull(event);
       assertEquals(event.getMessage(),"For product id "+p.getId()+" you have added more "+p.getQuantity()+" items.");
       assertEquals("brand-name", newProduct.getBrandName());
       assertEquals(event.getTransactionId() ,p.getId());
       assertEquals(event.getUserId() ,p.getSeller());

  }

    @Test
    void  testAddNewProduct() throws IOException {


        when(productDao.findByNameAndBrandNameAndSellerAndPriceAfterDiscount(eq(productDTO.getName()) , eq(productDTO.getBrandName()),eq(jwtUserPrincipal.getUserId()),  any(BigDecimal.class)))
                .thenReturn(Optional.empty());
        when(productDao.save(any(Product.class))).thenReturn(p);

        Product newProduct =  productService.addProduct(productDTO , jwtUserPrincipal);

        ArgumentCaptor<NotificationEvent> captor = ArgumentCaptor.forClass(NotificationEvent.class);
        verify(notificationEventProducer).publishNotificationEvent(captor.capture());
        NotificationEvent event= captor.getValue();
        assertNotNull(event);
        assertEquals(event.getMessage(),"Product id "+p.getId()+" is added successfully");
        assertEquals("brand-name", newProduct.getBrandName());
        assertEquals(event.getTransactionId() ,p.getId());
        assertEquals(event.getUserId() ,p.getSeller());

    }

    @Test
    void testAddProductImage() throws IOException {


        when(productDao.findById(1L))
                .thenReturn(Optional.of(p));
        when(productDao.save(p)).thenReturn(p);

        MockMultipartFile file = new MockMultipartFile("multipartFile", "photo.png", "image/png", new byte[]{1, 2, 3});

        jwtUserPrincipal = new JwtUserPrincipal(2L, "username-test-2");
        Product updatedProduct =   productService.addProductImage(1L, jwtUserPrincipal, file);
        ArgumentCaptor<NotificationEvent> captor=ArgumentCaptor.forClass(NotificationEvent.class);
        verify(notificationEventProducer).publishNotificationEvent(captor.capture());
     NotificationEvent event=   captor.getValue();
     assertEquals(1L, event.getTransactionId());
     assertEquals("Image is added successfully for product id "+updatedProduct.getId(), event.getMessage());
        assertEquals(Base64.getEncoder().encodeToString(new byte[]{1, 2, 3}), updatedProduct.getImage());

  }

  @Test
  public void testGetAvailableProduct(){


      List<ProductSummary> productSummaryList = new ArrayList<>();
      productSummaryList.add(ProductSummary.convertToProductFromProductSummary(p));
        when(productDao.findByQuantity()).thenReturn(productSummaryList);
      List<ProductSummary> respProductSummaryList  =   productService.getAvailableProduct();
        assertEquals( productSummaryList.get(0).getBrandName(), respProductSummaryList.get(0).getBrandName());
  }

  @Test
  public void testGetById(){

        when(productDao.findById(anyLong())).thenReturn(Optional.of(p));

      Product fetchedProduct =  productService.getById(1L);

      assertEquals(1L , fetchedProduct.getId());
  }
    @Test
    public void testGetByIdWithProductNotFoundException(){

        when(productDao.findById(anyLong())).thenReturn(Optional.empty());

        ProductNotFoundException exception =   assertThrows(ProductNotFoundException.class , ()->{
            productService.getById(1L);
       });

        assertNotNull(exception);
        assertEquals("No product is present with the id", exception.getMessage());

    }

    @Test
    public void testIsOrderCanBePlaced(){
        jwtUserPrincipal = new JwtUserPrincipal(1L, "username-test-2");

        when(productDao.findAllByIdForUpdate((List.of(1L)))).thenReturn(List.of(p));

     boolean canPlace =   productService.isOrderCanBePlaced(orderEvent);
     assertTrue(canPlace);
     ArgumentCaptor<NotificationEvent> captor = ArgumentCaptor.forClass(NotificationEvent.class);
     verify(notificationEventProducer).publishNotificationEvent(captor.capture());
     NotificationEvent event = captor.getValue();
     assertEquals(1L, event.getTransactionId());
     assertEquals(2L, event.getUserId());
     assertEquals( "Product id "+p.getId()+" has been reserved by customer id "+orderEvent.getUserId(), event.getMessage());


    }

    @Test
    public void testIsOrderCanBePlacedFailedWithInsufficientQuantityException(){
        jwtUserPrincipal = new JwtUserPrincipal(1L, "username-test-2");
        p.setQuantity(1L);

        List<OrderItemEvent> orderItemEventList = new ArrayList<>();
        orderItemEventList = new ArrayList<>();
        orderItemEventList.add(new OrderItemEvent(1L, 100L, new BigDecimal("5.0")));
        orderEvent = new OrderEvent();
        orderEvent.setOrderId(1L);
        orderEvent.setTotalAmount(new BigDecimal("10.00"));
        orderEvent.setUserId(1L);
        orderEvent.setItems(orderItemEventList);

        when(productDao.findAllByIdForUpdate((List.of(1L)))).thenReturn(List.of(p));

        InsufficientQuantityException insufficientQuantityException =   assertThrows(InsufficientQuantityException.class , ()->{
            productService.isOrderCanBePlaced(orderEvent);
        });

        assertNotNull(insufficientQuantityException);
        assertEquals("Don't have enough quantity", insufficientQuantityException.getMessage());
        verifyNoInteractions(notificationEventProducer);

    }

}
