package finos.traderx.tradeservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin("*")
@RestController
@RequestMapping(value="/health", produces="application/json")
public class HealthController {

	@GetMapping("/ready")
	public ResponseEntity<Boolean> isReady() {
		return ResponseEntity.ok(true);
	}

	@GetMapping("/alive")
	public ResponseEntity<Boolean> isAlive() {
		return ResponseEntity.ok(true);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> generalError(Exception e) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
	}
}
