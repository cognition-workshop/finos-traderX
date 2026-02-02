package finos.traderx.accountservice.controller;

import java.util.List;

import finos.traderx.accountservice.exceptions.ResourceNotFoundException;
import finos.traderx.accountservice.model.Account;
import finos.traderx.accountservice.service.AccountService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@CrossOrigin("*")
@RestController
@Validated
@RequestMapping(value="/account", produces="application/json")
@Tag(name = "Account Management", description = "APIs for managing trading accounts")
public class AccountController {

	@Autowired
	AccountService accountService;

	@Operation(
		summary = "Get account by ID",
		description = "Retrieves a specific trading account by its unique identifier"
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Account found successfully",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Account.class))),
		@ApiResponse(responseCode = "404", description = "Account not found",
			content = @Content(mediaType = "application/json")),
		@ApiResponse(responseCode = "500", description = "Internal server error",
			content = @Content(mediaType = "application/json"))
	})
	@GetMapping("/{id}")
	public ResponseEntity<Account> getAccountById(
			@Parameter(description = "Unique identifier of the account", required = true, example = "1")
			@PathVariable @Positive(message = "Account ID must be a positive number") int id) {
		Account retVal = this.accountService.getAccountById(id);
		return ResponseEntity.ok(retVal);
	}

	@Operation(
		summary = "Create a new account",
		description = "Creates a new trading account with the provided details"
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Account created successfully",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Account.class))),
		@ApiResponse(responseCode = "400", description = "Invalid account data provided",
			content = @Content(mediaType = "application/json")),
		@ApiResponse(responseCode = "500", description = "Internal server error",
			content = @Content(mediaType = "application/json"))
	})
	@PostMapping("/")
	public ResponseEntity<Account> createAccount(
			@Parameter(description = "Account details to create", required = true)
			@Valid @RequestBody Account account) {
		return ResponseEntity.ok(this.accountService.upsertAccount(account));
	}

	@Operation(
		summary = "Update an existing account",
		description = "Updates an existing trading account with the provided details"
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Account updated successfully",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Account.class))),
		@ApiResponse(responseCode = "400", description = "Invalid account data provided",
			content = @Content(mediaType = "application/json")),
		@ApiResponse(responseCode = "404", description = "Account not found",
			content = @Content(mediaType = "application/json")),
		@ApiResponse(responseCode = "500", description = "Internal server error",
			content = @Content(mediaType = "application/json"))
	})
	@PutMapping("/")
	public ResponseEntity<Account> updateAccount(
			@Parameter(description = "Account details to update", required = true)
			@Valid @RequestBody Account account) {
		return ResponseEntity.ok(this.accountService.upsertAccount(account));
	}

	@Operation(
		summary = "Get all accounts",
		description = "Retrieves a list of all trading accounts in the system"
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Accounts retrieved successfully",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Account.class))),
		@ApiResponse(responseCode = "500", description = "Internal server error",
			content = @Content(mediaType = "application/json"))
	})
	@GetMapping("/")
	public ResponseEntity<List<Account>> getAllAccount() {
		return ResponseEntity.ok(this.accountService.getAllAccount());
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<String> resourceNotFoundExceptionMapper(ResourceNotFoundException e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> generalError(Exception e) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
	}
}
