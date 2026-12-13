package com.app.product.controller;

import java.io.IOException;
import java.util.List;

import com.app.product.dto.request.ProductDTO;
import com.app.product.dto.response.ProductSummary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.app.product.jwt.dto.JwtUserPrincipal;
import com.app.product.model.Product;
import com.app.product.service.ProductService;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/product")
public class ProductController {

	@Autowired
	private ProductService productService;

	@GetMapping("/available")
	public ResponseEntity<List<ProductSummary>> getAvailableProduct() {
		return new ResponseEntity<>(productService.getAvailableProduct(), HttpStatus.OK);
	}

	@GetMapping("/{id}")
	public ResponseEntity<Product> getProductById(@PathVariable long id) {
		return new ResponseEntity<Product>(productService.getById(id), HttpStatus.OK);
	}

	@PostMapping
	@PreAuthorize("hasRole('SELLER')")
	public ResponseEntity<Product> addProduct(@RequestBody ProductDTO product,
											  @AuthenticationPrincipal JwtUserPrincipal jwtUserPrincipal) throws IOException {

		return new ResponseEntity<>(productService.addProduct(product, jwtUserPrincipal), HttpStatus.CREATED);
	}

	@PostMapping(value=  "/{id}/image", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE })
	@PreAuthorize("hasRole('SELLER')")
	public ResponseEntity<Product> addProductImage(
			@PathVariable Long id,
											  @AuthenticationPrincipal JwtUserPrincipal jwtUserPrincipal ,
											  @RequestParam MultipartFile multipartFile) throws IOException {

		return new ResponseEntity<>(productService.addProductImage(id, jwtUserPrincipal, multipartFile), HttpStatus.OK);
	}

}
