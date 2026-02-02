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

import finos.traderx.positionservice.model.Trade;
import finos.traderx.positionservice.service.TradeService;

@CrossOrigin("*")
@RestController
@Validated
@RequestMapping(value="/trades", produces="application/json")
@Tag(name = "Trade History", description = "APIs for retrieving trade history and blotter data")
public class TradeController {

	@Autowired
	TradeService tradeService;

	@Operation(
		summary = "Get trades by account ID",
		description = "Retrieves all executed trades for a specific account, providing trade blotter data"
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Trades retrieved successfully",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Trade.class))),
		@ApiResponse(responseCode = "400", description = "Invalid account ID provided",
			content = @Content(mediaType = "application/json")),
		@ApiResponse(responseCode = "500", description = "Internal server error",
			content = @Content(mediaType = "application/json"))
	})
	@GetMapping("/{accountId}")
	public ResponseEntity<List<Trade>> getByAccountId(
			@Parameter(description = "Unique identifier of the trading account", required = true, example = "1")
			@PathVariable @Positive(message = "Account ID must be a positive number") int accountId) {
		List<Trade> retVal = this.tradeService.getTradesByAccountID(accountId);
		return ResponseEntity.ok(retVal);
	}

	@Operation(
		summary = "Get all trades",
		description = "Retrieves all executed trades across all accounts in the system"
	)
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "All trades retrieved successfully",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Trade.class))),
		@ApiResponse(responseCode = "500", description = "Internal server error",
			content = @Content(mediaType = "application/json"))
	})
	@GetMapping("/")
	public ResponseEntity<List<Trade>> getAllTrades() {
		return ResponseEntity.ok(this.tradeService.getAllTrades());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> generalError(Exception e) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
	}
}
