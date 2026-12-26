package com.app.product.jwt.dto;

public class JwtUserPrincipal {

	private Long userId;
	private String username;

	public void setUserId(long userId) {
		this.userId = userId;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public JwtUserPrincipal(Long userId, String username) {
		this.userId = userId;
		this.username = username;
	}
}
