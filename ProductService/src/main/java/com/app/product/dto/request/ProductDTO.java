package com.app.product.dto.request;

import com.app.product.model.Product;
import jakarta.persistence.*;

import java.math.BigDecimal;

public class ProductDTO {



    private String name;
    private String brandName;
    private Long quantity;
    private BigDecimal MPR;

    private BigDecimal discount;

    private String description;


    public ProductDTO(String name, String brandName, BigDecimal MPR, Long quantity, BigDecimal discount,  String description) {
        this.name = name;
        this.brandName = brandName;
        this.MPR = MPR;
        this.quantity = quantity;
        this.discount = discount;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public BigDecimal getMPR() {
        return MPR;
    }

    public void setMPR(BigDecimal MPR) {
        this.MPR = MPR;
    }

    public Long getQuantity() {
        return quantity;
    }

    public void setQuantity(Long quantity) {
        this.quantity = quantity;
    }


    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public static Product convertToProductFromProductDTO(ProductDTO productDTO){
     return new Product(productDTO.getName(),productDTO.getBrandName(),productDTO.getQuantity(),
             productDTO.getMPR(), productDTO.getDiscount(),productDTO.getDescription());
    }
}
