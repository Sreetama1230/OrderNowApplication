package com.app.ai.dto.client;



import java.math.BigDecimal;


public class AccountDTO {


	private long accountId;
	private com.app.core.entity.event.enums.AccountType accountType;

	private BigDecimal amount;

	private long userId;


	private String name;

	public com.app.core.entity.event.enums.AccountType getAccountType() {
		return accountType;
	}

	public void setAccountType(com.app.core.entity.event.enums.AccountType accountType) {
		this.accountType = accountType;
	}

	public AccountDTO() {
		super();
	}

	public long getAccountId() {
		return accountId;
	}

	public void setAccountId(long accountId) {
		this.accountId = accountId;
	}

	public long getUserId() {
		return userId;
	}

	public void setUserId(long userId) {
		this.userId = userId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}



}
