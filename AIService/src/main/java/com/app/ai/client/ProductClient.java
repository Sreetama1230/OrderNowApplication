package com.app.ai.client;

import com.app.ai.dto.client.ProductDTO;
import com.app.ai.dto.client.ProductSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "ProductService" , url = "${services.product.url}")
public interface ProductClient {

    @GetMapping("/product/available")
    List<ProductSummary> getAvailableProduct() ;


    @GetMapping("/product/{id}")
    ProductDTO getProductById(@PathVariable("id") long id) ;
}

