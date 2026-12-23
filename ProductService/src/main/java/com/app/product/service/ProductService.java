package com.app.product.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import com.app.core.entity.event.NotificationEvent;
import com.app.product.dto.request.ProductDTO;
import com.app.product.dto.response.ProductSummary;
import com.app.product.jwt.dto.JwtUserPrincipal;
import com.app.product.kafka.service.producer.NotificationEventProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.app.core.entity.event.OrderEvent;
import com.app.core.entity.event.OrderItemEvent;
import com.app.product.exception.InsufficientQuantityException;
import com.app.product.exception.InvalidProductOrQuantityException;
import com.app.product.exception.ProductNotFoundException;
import com.app.product.model.Product;
import com.app.product.repo.ProductDao;

import jakarta.transaction.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProductService {

	@Autowired
	private ProductDao productDao;


	@Autowired
	private NotificationEventProducer notificationEventProducer;

	private static  Logger logger = LoggerFactory.getLogger(ProductService.class);

	@Transactional
	public Product addProduct(ProductDTO product ,  JwtUserPrincipal jwtUserPrincipal ) throws IOException {

		BigDecimal priceAfterDiscount = priceAfterDiscount(product);

		Optional<Product> dbProduct = productDao.findByNameAndBrandNameAndSellerAndPriceAfterDiscount(product.getName(),
				product.getBrandName(),jwtUserPrincipal.getUserId(), priceAfterDiscount);
		//if same price just increase the quantities
		if (dbProduct.isPresent()) {
			Product pd = dbProduct.get();
			pd.setQuantity(pd.getQuantity() + product.getQuantity());
			Product updatedProduct = productDao.save(pd);
			notificationEventProducer.publishNotificationEvent(new NotificationEvent(pd.getId() ,  "For product id "+pd.getId()+ " you have added more "+pd.getQuantity()+" items.", pd.getSeller()));
			return  updatedProduct;
		}

		Product newProduct = ProductDTO.convertToProductFromProductDTO(product);

		newProduct.setSeller(jwtUserPrincipal.getUserId());
		newProduct.setPriceAfterDiscount(priceAfterDiscount);

		Product newSavedProduct = productDao.save(newProduct);

		notificationEventProducer.publishNotificationEvent(new NotificationEvent(newSavedProduct.getId() , "Product id "+newSavedProduct.getId()+ " is added successfully", newSavedProduct.getSeller()));

		return newSavedProduct;
	}

	@Transactional
	public Product addProductImage(Long productId, JwtUserPrincipal jwtUserPrincipal, MultipartFile multipartFile) throws IOException {
		Product product = productDao.findById(productId).orElseThrow(() ->  new ProductNotFoundException("No product is present with the id"));
	//When one operand is a primitive long and the other is a Long,
	// Java unboxes the Long and compares the two as primitives. So the comparison is by value, not by reference.
		if(jwtUserPrincipal.getUserId() == product.getSeller()){
			String base64Image =
					Base64.getEncoder().encodeToString(multipartFile.getBytes());
			product.setImage(base64Image);
			product.setImageContentType(multipartFile.getContentType());
		}
		Product updatedProduct =  productDao.save(product);
		notificationEventProducer.publishNotificationEvent(new NotificationEvent(updatedProduct.getId() , "Image is added successfully for product id "+updatedProduct.getId(), updatedProduct.getSeller()));

		return product;
	}

	@Transactional
	public List<ProductSummary> getAvailableProduct() {
		return productDao.findByQuantity();
	}

	@Transactional
	public Product getById(Long id) {
		Product pd = productDao.findById(id)
				.orElseThrow(() -> new ProductNotFoundException("No product is present with the id"));

		return pd;

	}

	@Transactional
	public Product updateProduct(Product product) {

		return productDao.save(product);

	}

	private static BigDecimal priceAfterDiscount(ProductDTO product){
		if(product.getDiscount() == null){
			logger.info("discount amount is null so returning the MRP price");
			return product.getMPR();
		}

		if(  product.getDiscount().compareTo(BigDecimal.ZERO) == 0){
			return product.getMPR();
		}

		BigDecimal temp =
				product.getDiscount().multiply(product.getMPR());
		return product.getMPR() .subtract( temp.divide(new BigDecimal(100) , 2, RoundingMode.HALF_UP));
	}

	@Transactional
	public boolean isOrderCanBePlaced(OrderEvent event) {
		Map<Long, Long> ids = new HashMap<>();

		for (OrderItemEvent e : event.getItems()) {
			if (e.getProductId() <= 0 || e.getQuantity() <= 0) {
				throw new InvalidProductOrQuantityException("either product or quantity is not accurate");
			}
			ids.put(e.getProductId(), ids.getOrDefault(e.getProductId(), 0L) + e.getQuantity());

		}
		// to reducing the deadlock risks sorting it
		List<Product> products = productDao.findAllByIdForUpdate(ids.keySet().stream().sorted().toList());

		if (ids.size() != products.size()) {
			throw new ProductNotFoundException("One or more products do not exist");
		}
		List<Product> updatedProducts = new ArrayList<>();

		for (Product product : products) {

			if (product.getQuantity() < ids.get(product.getId())) {
				throw new InsufficientQuantityException("Don't have enough quantity");
			}
			product.setQuantity(product.getQuantity() - ids.get(product.getId()));
			notificationEventProducer.publishNotificationEvent(new NotificationEvent(event.getOrderId() , "Product id "+product.getId()+" has been reserved by customer id "+event.getUserId(), product.getSeller()));
			updatedProducts.add(product);
		}

		productDao.saveAll(updatedProducts);
		return true;
	}
}
