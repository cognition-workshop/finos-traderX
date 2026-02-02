package finos.traderx.positionservice.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import finos.traderx.positionservice.model.Position;
import finos.traderx.positionservice.service.PositionService;

@CrossOrigin("*")
@RestController
@Validated
@RequestMapping(value="/positions", produces="application/json")
@Tag(name = "Position Management", description = "APIs for retrieving trading positions and portfolio data")
public class PositionController {

	@Autowired
	PositionService positionService;

	@Operation(
		summary = "Get positions by account ID",
		description = "Retrieves all trading positions for a specific account, showing current holdings of securities"
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Positions retrieved successfully",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Position.class))),
		@ApiResponse(responseCode = "400", description = "Invalid account ID provided",
			content = @Content(mediaType = "application/json")),
		@ApiResponse(responseCode = "500", description = "Internal server error",
			content = @Content(mediaType = "application/json"))
	})
	@GetMapping("/{accountId}")
	public ResponseEntity<List<Position>> getByAccountId(
			@Parameter(description = "Unique identifier of the trading account", required = true, example = "1")
			@PathVariable @Positive(message = "Account ID must be a positive number") int accountId) {
		List<Position> retVal = this.positionService.getPositionsByAccountID(accountId);
		return ResponseEntity.ok(retVal);
	}

	@Operation(
		summary = "Get all positions",
		description = "Retrieves all trading positions across all accounts in the system"
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "All positions retrieved successfully",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Position.class))),
		@ApiResponse(responseCode = "500", description = "Internal server error",
			content = @Content(mediaType = "application/json"))
	})
	@GetMapping("/")
	public ResponseEntity<List<Position>> getAllPositions() {
		return ResponseEntity.ok(this.positionService.getAllPositions());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> generalError(Exception e) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
	}
}
