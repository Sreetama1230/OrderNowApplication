package com.app.product.dto.response;

import com.app.product.model.Product;


import java.math.BigDecimal;

public class ProductSummary {


    private long id;
    private String name;
    private String brandName;
    private Long quantity;
    private BigDecimal MPR;
    private Long seller;
    private BigDecimal discount;
    private BigDecimal priceAfterDiscount;
    private String description;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getQuantity() {
        return quantity;
    }

    public void setQuantity(Long quantity) {
        this.quantity = quantity;
    }

    public Long getSeller() {
        return seller;
    }

    public void setSeller(Long seller) {
        this.seller = seller;
    }

    public BigDecimal getMPR() {
        return MPR;
    }

    public void setMPR(BigDecimal MPR) {
        this.MPR = MPR;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    public BigDecimal getPriceAfterDiscount() {
        return priceAfterDiscount;
    }

    public void setPriceAfterDiscount(BigDecimal priceAfterDiscount) {
        this.priceAfterDiscount = priceAfterDiscount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProductSummary() {
    }

    public ProductSummary(long id, String name, String brandName, Long quantity, BigDecimal MPR, Long seller, BigDecimal discount, BigDecimal priceAfterDiscount, String description) {
        this.id = id;
        this.name = name;
        this.brandName = brandName;
        this.quantity = quantity;
        this.MPR = MPR;
        this.seller = seller;
        this.discount = discount;
        this.priceAfterDiscount = priceAfterDiscount;
        this.description = description;
    }

    public static ProductSummary convertToProductFromProductSummary(Product ps){
        return new ProductSummary(ps.getId(),ps.getName(),ps.getBrandName(),ps.getQuantity(),ps.getMPR(),ps.getSeller()
                ,ps.getDiscount(),ps.getPriceAfterDiscount(),ps.getDescription());
    }
}
