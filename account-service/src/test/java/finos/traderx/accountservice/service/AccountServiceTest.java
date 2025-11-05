package finos.traderx.accountservice.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import finos.traderx.accountservice.exceptions.ResourceNotFoundException;
import finos.traderx.accountservice.model.Account;
import finos.traderx.accountservice.repository.AccountRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        testAccount = new Account();
        testAccount.setId(1);
        testAccount.setDisplayName("Test Account");
    }

    @Test
    void testGetAllAccount_ReturnsEmptyList_WhenNoAccountsExist() {
        when(accountRepository.findAll()).thenReturn(new ArrayList<>());

        List<Account> result = accountService.getAllAccount();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(accountRepository, times(1)).findAll();
    }

    @Test
    void testGetAllAccount_ReturnsAccountList_WhenAccountsExist() {
        List<Account> accounts = new ArrayList<>();
        accounts.add(testAccount);
        
        Account secondAccount = new Account();
        secondAccount.setId(2);
        secondAccount.setDisplayName("Second Account");
        accounts.add(secondAccount);

        when(accountRepository.findAll()).thenReturn(accounts);

        List<Account> result = accountService.getAllAccount();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Test Account", result.get(0).getDisplayName());
        assertEquals("Second Account", result.get(1).getDisplayName());
        verify(accountRepository, times(1)).findAll();
    }

    @Test
    void testGetAccountById_ReturnsAccount_WhenAccountExists() {
        when(accountRepository.findById(1)).thenReturn(Optional.of(testAccount));

        Account result = accountService.getAccountById(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Test Account", result.getDisplayName());
        verify(accountRepository, times(1)).findById(1);
    }

    @Test
    void testGetAccountById_ThrowsResourceNotFoundException_WhenAccountDoesNotExist() {
        when(accountRepository.findById(anyInt())).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> accountService.getAccountById(999)
        );

        assertEquals("Account with id 999 not found", exception.getMessage());
        verify(accountRepository, times(1)).findById(999);
    }

    @Test
    void testGetAccountById_ThrowsResourceNotFoundException_WithCorrectMessage() {
        int nonExistentId = 12345;
        when(accountRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> accountService.getAccountById(nonExistentId)
        );

        assertTrue(exception.getMessage().contains("12345"));
        assertTrue(exception.getMessage().contains("not found"));
    }

    @Test
    void testUpsertAccount_CreatesNewAccount_WhenAccountDoesNotExist() {
        Account newAccount = new Account();
        newAccount.setDisplayName("New Account");

        when(accountRepository.save(any(Account.class))).thenReturn(newAccount);

        Account result = accountService.upsertAccount(newAccount);

        assertNotNull(result);
        assertEquals("New Account", result.getDisplayName());
        verify(accountRepository, times(1)).save(newAccount);
    }

    @Test
    void testUpsertAccount_UpdatesExistingAccount_WhenAccountExists() {
        testAccount.setDisplayName("Updated Account");
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

        Account result = accountService.upsertAccount(testAccount);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Updated Account", result.getDisplayName());
        verify(accountRepository, times(1)).save(testAccount);
    }

    @Test
    void testUpsertAccount_PreservesAccountId_WhenUpdating() {
        int originalId = 42;
        testAccount.setId(originalId);
        testAccount.setDisplayName("Modified Name");

        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

        Account result = accountService.upsertAccount(testAccount);

        assertNotNull(result);
        assertEquals(originalId, result.getId());
        verify(accountRepository, times(1)).save(testAccount);
    }

    @Test
    void testGetAllAccount_HandlesLargeNumberOfAccounts() {
        List<Account> largeAccountList = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            Account account = new Account();
            account.setId(i);
            account.setDisplayName("Account " + i);
            largeAccountList.add(account);
        }

        when(accountRepository.findAll()).thenReturn(largeAccountList);

        List<Account> result = accountService.getAllAccount();

        assertNotNull(result);
        assertEquals(1000, result.size());
        assertEquals("Account 1", result.get(0).getDisplayName());
        assertEquals("Account 1000", result.get(999).getDisplayName());
        verify(accountRepository, times(1)).findAll();
    }
}
