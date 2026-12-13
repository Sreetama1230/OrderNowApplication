package com.app.order.dto.response;

import java.math.BigDecimal;
public class ProductDTO {

	private long id;

	private String name;

	private String brandName;

	private Long quantity;

	private BigDecimal priceAfterDiscount;

	private Long seller;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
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

	public long getQuantity() {
		return quantity;
	}

	public void setQuantity(long quantity) {
		this.quantity = quantity;
	}

	public void setQuantity(Long quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getPriceAfterDiscount() {
		return priceAfterDiscount;
	}

	public void setPriceAfterDiscount(BigDecimal priceAfterDiscount) {
		this.priceAfterDiscount = priceAfterDiscount;
	}

	public void setSeller(Long seller) {
		this.seller = seller;
	}

	public long getSeller() {
		return seller;
	}

	public void setSeller(long seller) {
		this.seller = seller;
	}

	public ProductDTO() {
		super();
	}


	public ProductDTO(String name, String brandName, Long quantity, BigDecimal priceAfterDiscount, Long seller) {
		this.name = name;
		this.brandName = brandName;
		this.quantity = quantity;
		this.priceAfterDiscount = priceAfterDiscount;
		this.seller = seller;
	}
}
