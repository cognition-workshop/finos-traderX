package finos.traderx.accountservice.controller;

import java.util.List;

import finos.traderx.accountservice.exceptions.ResourceNotFoundException;
import finos.traderx.accountservice.model.AccountUser;
import finos.traderx.accountservice.model.Person;
import finos.traderx.accountservice.service.AccountUserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@CrossOrigin("*")
@RestController
@Validated
@RequestMapping(value="/accountuser", produces="application/json")
@Tag(name = "Account User Management", description = "APIs for managing user assignments to trading accounts")
public class AccountUserController {

	private static final Logger logger = LoggerFactory.getLogger(AccountUserController.class);

	private RestTemplate restTemplate = new RestTemplate();

	@Autowired
	AccountUserService accountUserService;

	@Value("${people.service.url}")
	private String peopleServiceAddress;

	@Operation(
		summary = "Get account user by ID",
		description = "Retrieves a specific account-user association by its unique identifier"
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Account user found successfully",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = AccountUser.class))),
		@ApiResponse(responseCode = "404", description = "Account user not found",
			content = @Content(mediaType = "application/json")),
		@ApiResponse(responseCode = "500", description = "Internal server error",
			content = @Content(mediaType = "application/json"))
	})
	@GetMapping("/{id}")
	public ResponseEntity<AccountUser> getAccountUserById(
			@Parameter(description = "Unique identifier of the account user association", required = true, example = "1")
			@PathVariable @Positive(message = "Account user ID must be a positive number") int id) {
		AccountUser retVal = this.accountUserService.getAccountUserById(id);
		return ResponseEntity.ok(retVal);
	}

	@Operation(
		summary = "Create a new account user association",
		description = "Associates a user with a trading account. Validates that the user exists in the People service before creating the association."
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Account user association created successfully",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = AccountUser.class))),
		@ApiResponse(responseCode = "400", description = "Invalid account user data provided",
			content = @Content(mediaType = "application/json")),
		@ApiResponse(responseCode = "404", description = "User not found in People service",
			content = @Content(mediaType = "application/json")),
		@ApiResponse(responseCode = "500", description = "Internal server error",
			content = @Content(mediaType = "application/json"))
	})
	@PostMapping("/")
	public ResponseEntity<AccountUser> createAccountUser(
			@Parameter(description = "Account user association details to create", required = true)
			@Valid @RequestBody AccountUser accountUser) {
		if (validatePerson(accountUser.getUsername())) {
			return ResponseEntity.ok(this.accountUserService.upsertAccountUser(accountUser));
		}
		else {
			throw new ResourceNotFoundException(accountUser.getUsername() + " not found in People service.");
		}
	}

	@Operation(
		summary = "Update an existing account user association",
		description = "Updates an existing account-user association with the provided details"
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Account user association updated successfully",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = AccountUser.class))),
		@ApiResponse(responseCode = "400", description = "Invalid account user data provided",
			content = @Content(mediaType = "application/json")),
		@ApiResponse(responseCode = "404", description = "Account user association not found",
			content = @Content(mediaType = "application/json")),
		@ApiResponse(responseCode = "500", description = "Internal server error",
			content = @Content(mediaType = "application/json"))
	})
	@PutMapping("/")
	public ResponseEntity<AccountUser> updateAccountUser(
			@Parameter(description = "Account user association details to update", required = true)
			@Valid @RequestBody AccountUser accountUser) {
		return ResponseEntity.ok(this.accountUserService.upsertAccountUser(accountUser));
	}

	@Operation(
		summary = "Get all account user associations",
		description = "Retrieves a list of all user-account associations in the system"
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Account user associations retrieved successfully",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = AccountUser.class))),
		@ApiResponse(responseCode = "500", description = "Internal server error",
			content = @Content(mediaType = "application/json"))
	})
	@GetMapping("/")
	public ResponseEntity<List<AccountUser>> getAllAccountUsers() {
		return ResponseEntity.ok(this.accountUserService.getAllAccountUsers());
	}

	private boolean validatePerson(String username) {
		String url = this.peopleServiceAddress + "/People/GetPerson" + "?LogonId=" + username;
		ResponseEntity<Person> response = null;

		try {
			response = this.restTemplate.getForEntity(url, Person.class);
			logger.info("Validated person " + response.getBody().toString());
			return true;
		}
		catch (HttpClientErrorException ex) {
			if (ex.getStatusCode().value() == 404) {
				logger.info(username + " not found in People service.");
			}
			else {
				logger.error(ex.getMessage());
			}
			return false;
		}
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
