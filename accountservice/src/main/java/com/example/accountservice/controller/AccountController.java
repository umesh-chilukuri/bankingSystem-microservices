package com.example.accountservice.controller;




import com.example.accountservice.dto.CreateAccountRequest;
import com.example.accountservice.model.Account;
import com.example.accountservice.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;
    public AccountController(AccountService accountService) { this.accountService = accountService; }

    @PostMapping
    public ResponseEntity<Account> createAccount(@Valid @RequestBody CreateAccountRequest req) {
        Account acc = accountService.createAccount(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(acc);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<Account> getAccount(@PathVariable String accountNumber) {
        Account acc = accountService.getByAccountNumber(accountNumber);
        return ResponseEntity.ok(acc);
    }

    @PutMapping("/{accountNumber}/balance")
    public ResponseEntity<Account> updateBalance(@PathVariable String accountNumber, @RequestParam Double balance) {
        Account acc = accountService.updateBalance(accountNumber, balance);
        return ResponseEntity.ok(acc);
    }

    @DeleteMapping("/{accountNumber}")
    public ResponseEntity<Void> deleteAccount(@PathVariable String accountNumber) {
        accountService.deleteAccount(accountNumber);
        return ResponseEntity.ok().build();
    }
}
