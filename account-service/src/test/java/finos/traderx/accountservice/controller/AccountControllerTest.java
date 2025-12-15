package finos.traderx.accountservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import finos.traderx.accountservice.exceptions.ResourceNotFoundException;
import finos.traderx.accountservice.model.Account;
import finos.traderx.accountservice.service.AccountService;

@WebMvcTest(AccountController.class)
@DisplayName("AccountController Integration Tests")
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Autowired
    private ObjectMapper objectMapper;

    private Account testAccount;
    private Account testAccount2;

    @BeforeEach
    void setUp() {
        testAccount = new Account();
        testAccount.setId(1);
        testAccount.setDisplayName("Test Trading Account");

        testAccount2 = new Account();
        testAccount2.setId(2);
        testAccount2.setDisplayName("Secondary Account");
    }

    @Test
    @DisplayName("GET /account/{id} - Should return account when valid ID is provided")
    void getAccountById_ShouldReturnAccount_WhenAccountExists() throws Exception {
        when(accountService.getAccountById(1)).thenReturn(testAccount);

        mockMvc.perform(get("/account/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.displayName").value("Test Trading Account"));
    }

    @Test
    @DisplayName("GET /account/{id} - Should return 404 when account does not exist")
    void getAccountById_ShouldReturn404_WhenAccountDoesNotExist() throws Exception {
        when(accountService.getAccountById(999))
            .thenThrow(new ResourceNotFoundException("Account with id 999 not found"));

        mockMvc.perform(get("/account/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /account/ - Should return all accounts")
    void getAllAccount_ShouldReturnAllAccounts() throws Exception {
        List<Account> accounts = Arrays.asList(testAccount, testAccount2);
        when(accountService.getAllAccount()).thenReturn(accounts);

        mockMvc.perform(get("/account/")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].displayName").value("Test Trading Account"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].displayName").value("Secondary Account"));
    }

    @Test
    @DisplayName("GET /account/ - Should return empty array when no accounts exist")
    void getAllAccount_ShouldReturnEmptyArray_WhenNoAccountsExist() throws Exception {
        when(accountService.getAllAccount()).thenReturn(Arrays.asList());

        mockMvc.perform(get("/account/")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("POST /account/ - Should create new account")
    void createAccount_ShouldCreateAndReturnAccount() throws Exception {
        Account newAccount = new Account();
        newAccount.setDisplayName("New Trading Account");

        Account savedAccount = new Account();
        savedAccount.setId(3);
        savedAccount.setDisplayName("New Trading Account");

        when(accountService.upsertAccount(any(Account.class))).thenReturn(savedAccount);

        mockMvc.perform(post("/account/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newAccount)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.displayName").value("New Trading Account"));
    }

    @Test
    @DisplayName("PUT /account/ - Should update existing account")
    void updateAccount_ShouldUpdateAndReturnAccount() throws Exception {
        testAccount.setDisplayName("Updated Account Name");
        when(accountService.upsertAccount(any(Account.class))).thenReturn(testAccount);

        mockMvc.perform(put("/account/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testAccount)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.displayName").value("Updated Account Name"));
    }

    @Test
    @DisplayName("Should handle internal server error gracefully")
    void shouldHandleInternalServerError() throws Exception {
        when(accountService.getAllAccount())
            .thenThrow(new RuntimeException("Database connection failed"));

        mockMvc.perform(get("/account/")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }
}
