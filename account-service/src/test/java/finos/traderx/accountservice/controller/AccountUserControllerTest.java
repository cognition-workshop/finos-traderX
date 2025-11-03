package finos.traderx.accountservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import finos.traderx.accountservice.model.AccountUser;
import finos.traderx.accountservice.model.Person;
import finos.traderx.accountservice.service.AccountUserService;

@WebMvcTest(AccountUserController.class)
class AccountUserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AccountUserService accountUserService;

    @MockBean
    private RestTemplate restTemplate;

    private AccountUser validAccountUser;
    private Person validPerson;

    @BeforeEach
    void setUp() {
        validAccountUser = new AccountUser();
        validAccountUser.setUsername("john.doe");
        validAccountUser.setAccountId(100);

        validPerson = new Person();
        validPerson.setLogonId("john.doe");
        validPerson.setFullName("John Doe");
    }

    @Test
    void getAccountUserById_WithValidId_ShouldReturnAccountUser() throws Exception {
        when(accountUserService.getAccountUserById(1)).thenReturn(validAccountUser);

        mockMvc.perform(get("/accountuser/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("john.doe"))
                .andExpect(jsonPath("$.accountId").value(100));

        verify(accountUserService).getAccountUserById(1);
    }

    @Test
    void createAccountUser_WithValidPerson_ShouldReturnCreatedAccountUser() throws Exception {
        when(restTemplate.getForEntity(anyString(), eq(Person.class)))
            .thenReturn(ResponseEntity.ok(validPerson));
        when(accountUserService.upsertAccountUser(any(AccountUser.class)))
            .thenReturn(validAccountUser);

        mockMvc.perform(post("/accountuser/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validAccountUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("john.doe"));

        verify(accountUserService).upsertAccountUser(any(AccountUser.class));
    }

    @Test
    void createAccountUser_WithInvalidPerson_ShouldReturnNotFound() throws Exception {
        when(restTemplate.getForEntity(anyString(), eq(Person.class)))
            .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        mockMvc.perform(post("/accountuser/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validAccountUser)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateAccountUser_WithValidData_ShouldReturnUpdatedAccountUser() throws Exception {
        when(accountUserService.upsertAccountUser(any(AccountUser.class)))
            .thenReturn(validAccountUser);

        mockMvc.perform(put("/accountuser/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validAccountUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("john.doe"));

        verify(accountUserService).upsertAccountUser(any(AccountUser.class));
    }

    @Test
    void getAllAccountUsers_ShouldReturnListOfAccountUsers() throws Exception {
        AccountUser user1 = new AccountUser();
        user1.setUsername("john.doe");
        user1.setAccountId(100);
        
        AccountUser user2 = new AccountUser();
        user2.setUsername("jane.smith");
        user2.setAccountId(101);
        
        List<AccountUser> users = Arrays.asList(user1, user2);
        when(accountUserService.getAllAccountUsers()).thenReturn(users);

        mockMvc.perform(get("/accountuser/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("john.doe"))
                .andExpect(jsonPath("$[1].username").value("jane.smith"));

        verify(accountUserService).getAllAccountUsers();
    }

    @Test
    void createAccountUser_WithPeopleServiceError_ShouldReturnNotFound() throws Exception {
        when(restTemplate.getForEntity(anyString(), eq(Person.class)))
            .thenThrow(new HttpClientErrorException(HttpStatus.INTERNAL_SERVER_ERROR));

        mockMvc.perform(post("/accountuser/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validAccountUser)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createAccountUser_WithDifferentUsername_ShouldValidateCorrectly() throws Exception {
        validAccountUser.setUsername("different.user");
        when(restTemplate.getForEntity(anyString(), eq(Person.class)))
            .thenReturn(ResponseEntity.ok(validPerson));
        when(accountUserService.upsertAccountUser(any(AccountUser.class)))
            .thenReturn(validAccountUser);

        mockMvc.perform(post("/accountuser/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validAccountUser)))
                .andExpect(status().isOk());

        verify(accountUserService).upsertAccountUser(any(AccountUser.class));
    }
}
