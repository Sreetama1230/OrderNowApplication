package com.app.order.controller;

import com.app.order.dto.request.OrderCancellationRequest;
import com.app.order.dto.response.OrderCancellationResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.order.dto.request.OrderCheckOutRequest;
import com.app.order.dto.request.OrderRequest;
import com.app.order.dto.response.CheckOutResponse;
import com.app.order.jwt.JwtUserPrincipal;
import com.app.order.model.Order;
import com.app.order.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

	private final OrderService orderService;

	OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping("/addtocart")
	@PreAuthorize("hasRole('BUYER')")
	public ResponseEntity<Order> placeOrder(@RequestBody OrderRequest order,
			@AuthenticationPrincipal JwtUserPrincipal principal) {
		return new ResponseEntity<Order>(orderService.addToCartOrder(order, principal), HttpStatus.CREATED);
	}

	@PostMapping("/checkout")
	@PreAuthorize("hasRole('BUYER')")
	public ResponseEntity<CheckOutResponse> checkoutOrder(@RequestBody OrderCheckOutRequest checkOutRequest,
			@AuthenticationPrincipal JwtUserPrincipal principal) {
		return new ResponseEntity<>(orderService.checkout(checkOutRequest, principal),
				HttpStatus.ACCEPTED);
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasRole('BUYER')")
	public ResponseEntity<Order> getById(@PathVariable long id,
			@AuthenticationPrincipal JwtUserPrincipal jwtUserPrincipal) {
		return new ResponseEntity<>(orderService.getOrderByUserId(id, jwtUserPrincipal.getUserId()),
				HttpStatus.OK);
	}

	// get the list of orders of the user
	@GetMapping
	@PreAuthorize("hasRole('BUYER')")
	public ResponseEntity<List<Order>> getById(
											   @AuthenticationPrincipal JwtUserPrincipal jwtUserPrincipal) {
		return new ResponseEntity<>(orderService.getOrdersByUserId( jwtUserPrincipal.getUserId()),
				HttpStatus.OK);
	}

	@PostMapping("/cancel")
	@PreAuthorize("hasRole('BUYER')")
	public ResponseEntity<OrderCancellationResponse> cancelOrder(
			@RequestBody OrderCancellationRequest orderCancellationRequestion) {
		return new ResponseEntity<>(
				orderService.cancelOrder(orderCancellationRequestion), HttpStatus.OK);
	}

}
