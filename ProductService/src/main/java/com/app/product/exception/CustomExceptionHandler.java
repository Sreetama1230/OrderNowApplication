package com.app.product.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.app.product.error.dto.ErrorDTO;

@ControllerAdvice
public class CustomExceptionHandler {

	
	@ExceptionHandler
	public ResponseEntity<ErrorDTO> handleProductNotFoundException(ProductNotFoundException exception) {
		return new ResponseEntity<ErrorDTO>(new ErrorDTO(exception.getMessage(), HttpStatus.NOT_FOUND),
				HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorDTO> handleInvalidOrderException(InvalidOrderException exception) {
		return new ResponseEntity<ErrorDTO>(new ErrorDTO(exception.getMessage(), HttpStatus.NOT_FOUND),
				HttpStatus.NOT_FOUND);
	}
	
	
	@ExceptionHandler
	public ResponseEntity<ErrorDTO> handleInsufficientQuantityException(InsufficientQuantityException exception) {
		return new ResponseEntity<ErrorDTO>(new ErrorDTO(exception.getMessage(), HttpStatus.NOT_FOUND),
				HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorDTO> handleInvalidProductOrQuantityException(InvalidProductOrQuantityException exception) {
		return new ResponseEntity<ErrorDTO>(new ErrorDTO(exception.getMessage(), HttpStatus.NOT_FOUND),
				HttpStatus.NOT_FOUND);
	}
}
