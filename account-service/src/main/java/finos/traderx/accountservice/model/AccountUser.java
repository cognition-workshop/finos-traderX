package finos.traderx.accountservice.model;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "Accountusers")
@IdClass(AccountUserID.class)
@Schema(description = "Association between a user and a trading account, granting the user access to trade on the account")
public class AccountUser implements Serializable {

	@Id
	@Column(name = "AccountID")
	@NotNull(message = "Account ID is required")
	@Positive(message = "Account ID must be a positive number")
	@Schema(description = "Unique identifier of the trading account", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	Integer accountId;

	@Id
	@Column(name = "Username")
	@NotBlank(message = "Username is required")
	@Size(min = 1, max = 50, message = "Username must be between 1 and 50 characters")
	@Schema(description = "Username of the person to associate with the account", example = "jsmith", requiredMode = Schema.RequiredMode.REQUIRED)
	String username;

	public String getUsername() {
		return this.username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public Integer getAccountId() {
		return this.accountId;
	}

	public void setAccountId(Integer accountId) {
		this.accountId = accountId;
	}

}
