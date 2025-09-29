package finos.traderx.accountservice.controller;

import java.util.List;

import finos.traderx.accountservice.exceptions.ResourceNotFoundException;
import finos.traderx.accountservice.model.Account;
import finos.traderx.accountservice.service.AccountService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
@RequestMapping(value="/account", produces="application/json")
public class AccountController {

	@Autowired
	AccountService accountService;
	
	@Autowired
	private MeterRegistry meterRegistry;
	
	private Counter accountOperationsCounter;
	private Timer accountQueryTimer;
	
	@PostConstruct
	public void initMetrics() {
		accountOperationsCounter = Counter.builder("traderx.accounts.operations")
			.description("Number of account operations performed")
			.register(meterRegistry);
		
		accountQueryTimer = Timer.builder("traderx.accounts.query.time")
			.description("Time taken to query accounts")
			.register(meterRegistry);
	}

	@GetMapping("/{id}")
	public ResponseEntity<Account> getAccountById(@PathVariable int id) {
		Timer.Sample sample = Timer.start(meterRegistry);
		try {
			Account retVal = this.accountService.getAccountById(id);
			accountOperationsCounter.increment();
			return ResponseEntity.ok(retVal);
		} finally {
			sample.stop(accountQueryTimer);
		}
	}

	@PostMapping("/")
	public ResponseEntity<Account> createAccount(@RequestBody Account account) {
		accountOperationsCounter.increment();
		return ResponseEntity.ok(this.accountService.upsertAccount(account));
	}

	@PutMapping("/")
	public ResponseEntity<Account> updateAccount(@RequestBody Account account) {
		accountOperationsCounter.increment();
		return ResponseEntity.ok(this.accountService.upsertAccount(account));
	}

	@GetMapping("/")
	public ResponseEntity<List<Account>> getAllAccount() {
		Timer.Sample sample = Timer.start(meterRegistry);
		try {
			accountOperationsCounter.increment();
			return (ResponseEntity<List<Account>>) ResponseEntity.ok(this.accountService.getAllAccount());
		} finally {
			sample.stop(accountQueryTimer);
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
