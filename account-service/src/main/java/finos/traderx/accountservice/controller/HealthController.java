package finos.traderx.accountservice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import finos.traderx.accountservice.model.Account;
import finos.traderx.accountservice.service.AccountService;

@CrossOrigin("*")
@RestController
@RequestMapping(value="/health", produces="application/json")
public class HealthController {

	@Autowired
	AccountService accountService;

	@GetMapping("/ready")
	public ResponseEntity<Boolean> isReady() {
		List<Account> accounts = this.accountService.getAllAccount();
		return ResponseEntity.ok(accounts != null);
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
