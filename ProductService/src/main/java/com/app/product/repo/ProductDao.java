package com.app.product.repo;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.app.product.dto.response.ProductSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.app.product.model.Product;

import jakarta.persistence.LockModeType;

@Repository
public interface ProductDao extends JpaRepository<Product, Long> {

	public Optional<Product> findByNameAndBrandNameAndSellerAndPriceAfterDiscount(String name, String brandName, Long seller,
			BigDecimal priceAfterDiscount);

	@Query("SELECT new com.app.product.dto.response.ProductSummary ( p.id, p.name, p.brandName,p.quantity, p.MPR,  p.seller, p.discount, p.priceAfterDiscount,p.description) FROM Product p where p.quantity > 0")
	public List<ProductSummary> findByQuantity();

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM Product p WHERE p.id IN :ids")
	List<Product> findAllByIdForUpdate(@Param("ids") Collection<Long> ids);

}
