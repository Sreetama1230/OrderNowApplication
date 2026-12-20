package com.app.ai.dto.client;

import java.math.BigDecimal;

public class ProductDTO {

	private long id;

	private String name;

	private String brandName;

	private Long quantity;

	private BigDecimal MPR;

	private Long seller;

	private BigDecimal discount;

	private BigDecimal priceAfterDiscount;

	private String description;
	private String image;

	private String imageContentType;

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

	public BigDecimal getMPR() {
		return MPR;
	}

	public void setMPR(BigDecimal MPR) {
		this.MPR = MPR;
	}

	public Long getSeller() {
		return seller;
	}

	public void setSeller(Long seller) {
		this.seller = seller;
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

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

	public String getImageContentType() {
		return imageContentType;
	}

	public void setImageContentType(String imageContentType) {
		this.imageContentType = imageContentType;
	}

	public ProductDTO(long id, String name, Long quantity, String brandName, BigDecimal MPR, Long seller, BigDecimal discount, BigDecimal priceAfterDiscount, String description, String image, String imageContentType) {
		this.id = id;
		this.name = name;
		this.quantity = quantity;
		this.brandName = brandName;
		this.MPR = MPR;
		this.seller = seller;
		this.discount = discount;
		this.priceAfterDiscount = priceAfterDiscount;
		this.description = description;
		this.image = image;
		this.imageContentType = imageContentType;
	}

	public ProductDTO() {
	}
}
