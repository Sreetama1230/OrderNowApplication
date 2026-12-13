package com.app.product.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
public class Product {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	@Column(nullable = false)
	private String name;
	@Column(nullable = false)
	private String brandName;

	//considering packaging food only
	@Column(nullable = false)
	private Long quantity;
	@Column(nullable = false)
	private BigDecimal MPR;
	@Column(nullable = false)
	private Long seller;
	@Column
	private BigDecimal discount;
	@Column
	private BigDecimal priceAfterDiscount;

	@Column
	private String description;

	@Column(columnDefinition = "TEXT")
	private String image;

	private String imageContentType;


	public Product() {

	}

	public String getImageContentType() {
		return imageContentType;
	}

	public void setImageContentType(String imageContentType) {
		this.imageContentType = imageContentType;
	}

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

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



	public Product(String name, String brandName, Long quantity, BigDecimal MPR, BigDecimal discount, String description) {
		this.name = name;
		this.brandName = brandName;
		this.quantity = quantity;
		this.MPR = MPR;
		this.discount = discount;
		this.description = description;
	}

	public Product(long id, String name, String brandName, Long quantity, BigDecimal MPR, Long seller, BigDecimal discount, BigDecimal priceAfterDiscount, String description) {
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
}
