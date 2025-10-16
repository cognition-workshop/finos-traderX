package finos.traderx.positionservice.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
@RequestMapping(value="/positions", produces="application/json")
public class PositionController {

	private static final Logger logger = LoggerFactory.getLogger(PositionController.class);

	@Autowired
	PositionService positionService;
 

	@GetMapping("/{accountId}")
	public ResponseEntity<List<Position>> getByAccountId(@PathVariable int accountId) {
		logger.info("Request received for positions by account ID: {}", accountId);
		
		List<Position> retVal = this.positionService.getPositionsByAccountID(accountId);
		
		logger.debug("Returning {} positions for account {}", retVal.size(), accountId);
		return ResponseEntity.ok(retVal);
	}

	@GetMapping("/")
	public ResponseEntity<List<Position>> getAllPositions() {
		logger.info("Request received for all positions");
		
		List<Position> positions = this.positionService.getAllPositions();
		
		logger.debug("Returning {} total positions", positions.size());
		return ResponseEntity.ok(positions);
	}


	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> generalError(Exception e) {
		logger.error("Error processing position request: {}", e.getMessage(), e);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
	}
}
