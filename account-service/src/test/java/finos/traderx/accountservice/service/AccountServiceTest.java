package finos.traderx.accountservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import finos.traderx.accountservice.exceptions.ResourceNotFoundException;
import finos.traderx.accountservice.model.Account;
import finos.traderx.accountservice.repository.AccountRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("AccountService Unit Tests")
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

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
    @DisplayName("Should return all accounts when getAllAccount is called")
    void getAllAccount_ShouldReturnAllAccounts() {
        List<Account> expectedAccounts = Arrays.asList(testAccount, testAccount2);
        when(accountRepository.findAll()).thenReturn(expectedAccounts);

        List<Account> result = accountService.getAllAccount();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Test Trading Account", result.get(0).getDisplayName());
        assertEquals("Secondary Account", result.get(1).getDisplayName());
        verify(accountRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no accounts exist")
    void getAllAccount_ShouldReturnEmptyList_WhenNoAccountsExist() {
        when(accountRepository.findAll()).thenReturn(Arrays.asList());

        List<Account> result = accountService.getAllAccount();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(accountRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return account when valid ID is provided")
    void getAccountById_ShouldReturnAccount_WhenAccountExists() {
        when(accountRepository.findById(1)).thenReturn(Optional.of(testAccount));

        Account result = accountService.getAccountById(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Test Trading Account", result.getDisplayName());
        verify(accountRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when account does not exist")
    void getAccountById_ShouldThrowException_WhenAccountDoesNotExist() {
        when(accountRepository.findById(999)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> accountService.getAccountById(999)
        );

        assertTrue(exception.getMessage().contains("999"));
        verify(accountRepository, times(1)).findById(999);
    }

    @Test
    @DisplayName("Should save and return account when upsertAccount is called with new account")
    void upsertAccount_ShouldSaveAndReturnAccount_WhenNewAccount() {
        Account newAccount = new Account();
        newAccount.setDisplayName("New Trading Account");
        
        when(accountRepository.save(newAccount)).thenReturn(testAccount);

        Account result = accountService.upsertAccount(newAccount);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Test Trading Account", result.getDisplayName());
        verify(accountRepository, times(1)).save(newAccount);
    }

    @Test
    @DisplayName("Should update and return account when upsertAccount is called with existing account")
    void upsertAccount_ShouldUpdateAndReturnAccount_WhenExistingAccount() {
        testAccount.setDisplayName("Updated Account Name");
        when(accountRepository.save(testAccount)).thenReturn(testAccount);

        Account result = accountService.upsertAccount(testAccount);

        assertNotNull(result);
        assertEquals("Updated Account Name", result.getDisplayName());
        verify(accountRepository, times(1)).save(testAccount);
    }
}
