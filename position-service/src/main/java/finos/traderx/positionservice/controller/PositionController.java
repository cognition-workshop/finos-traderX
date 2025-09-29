package finos.traderx.positionservice.controller;

import java.util.List;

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
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import javax.annotation.PostConstruct;

@CrossOrigin("*")
@RestController
@RequestMapping(value="/positions", produces="application/json")
public class PositionController {

	@Autowired
	PositionService positionService;
	
	@Autowired
	private MeterRegistry meterRegistry;
	
	private Counter positionLookupCounter;
	private Timer positionQueryTimer;
	
	@PostConstruct
	public void initMetrics() {
		positionLookupCounter = Counter.builder("traderx.positions.lookups")
			.description("Number of position lookups performed")
			.register(meterRegistry);
		
		positionQueryTimer = Timer.builder("traderx.positions.query.time")
			.description("Time taken to query positions")
			.register(meterRegistry);
	}

	@GetMapping("/{accountId}")
	public ResponseEntity<List<Position>> getByAccountId(@PathVariable int accountId) {
		Timer.Sample sample = Timer.start(meterRegistry);
		try {
			List<Position> retVal = this.positionService.getPositionsByAccountID(accountId);
			positionLookupCounter.increment();
			return ResponseEntity.ok(retVal);
		} finally {
			sample.stop(positionQueryTimer);
		}
	}

	@GetMapping("/")
	public ResponseEntity<List<Position>> getAllPositions() {
		Timer.Sample sample = Timer.start(meterRegistry);
		try {
			positionLookupCounter.increment();
			return ResponseEntity.ok(this.positionService.getAllPositions());
		} finally {
			sample.stop(positionQueryTimer);
		}
	}


	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> generalError(Exception e) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
	}
}
