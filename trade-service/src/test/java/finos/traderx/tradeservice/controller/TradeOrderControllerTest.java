package finos.traderx.tradeservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import finos.traderx.messaging.Publisher;
import finos.traderx.tradeservice.model.Account;
import finos.traderx.tradeservice.model.Security;
import finos.traderx.tradeservice.model.TradeOrder;
import finos.traderx.tradeservice.model.TradeSide;

@WebMvcTest(TradeOrderController.class)
class TradeOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private Publisher<TradeOrder> tradePublisher;

    @MockBean
    private RestTemplate restTemplate;

    private TradeOrder validTradeOrder;
    private Security validSecurity;
    private Account validAccount;

    @BeforeEach
    void setUp() {
        validTradeOrder = new TradeOrder();
        validTradeOrder.setId("test-trade-1");
        validTradeOrder.setSecurity("AAPL");
        validTradeOrder.setQuantity(100);
        validTradeOrder.setAccountId(1);
        validTradeOrder.setSide(TradeSide.Buy);

        validSecurity = new Security();
        validAccount = new Account();
    }

    @Test
    void createTradeOrder_WithValidData_ShouldReturnOk() throws Exception {
        when(restTemplate.getForEntity(anyString(), eq(Security.class)))
            .thenReturn(ResponseEntity.ok(validSecurity));
        when(restTemplate.getForEntity(anyString(), eq(Account.class)))
            .thenReturn(ResponseEntity.ok(validAccount));

        mockMvc.perform(post("/trade/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validTradeOrder)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.security").value("AAPL"))
                .andExpect(jsonPath("$.quantity").value(100))
                .andExpect(jsonPath("$.accountId").value(1));

        verify(tradePublisher).publish(eq("/trades"), any(TradeOrder.class));
    }

    @Test
    void createTradeOrder_WithInvalidTicker_ShouldReturnNotFound() throws Exception {
        when(restTemplate.getForEntity(anyString(), eq(Security.class)))
            .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        mockMvc.perform(post("/trade/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validTradeOrder)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createTradeOrder_WithInvalidAccount_ShouldReturnNotFound() throws Exception {
        when(restTemplate.getForEntity(anyString(), eq(Security.class)))
            .thenReturn(ResponseEntity.ok(validSecurity));
        when(restTemplate.getForEntity(anyString(), eq(Account.class)))
            .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        mockMvc.perform(post("/trade/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validTradeOrder)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createTradeOrder_WithMissingQuantity_ShouldReturnBadRequest() throws Exception {
        validTradeOrder.setQuantity(null);

        mockMvc.perform(post("/trade/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validTradeOrder)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTradeOrder_WithNegativeQuantity_ShouldReturnBadRequest() throws Exception {
        validTradeOrder.setQuantity(-10);

        mockMvc.perform(post("/trade/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validTradeOrder)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTradeOrder_WithZeroQuantity_ShouldReturnBadRequest() throws Exception {
        validTradeOrder.setQuantity(0);

        mockMvc.perform(post("/trade/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validTradeOrder)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTradeOrder_WithMissingAccountId_ShouldReturnBadRequest() throws Exception {
        validTradeOrder.setAccountId(null);

        mockMvc.perform(post("/trade/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validTradeOrder)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTradeOrder_WithNegativeAccountId_ShouldReturnBadRequest() throws Exception {
        validTradeOrder.setAccountId(-1);

        mockMvc.perform(post("/trade/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validTradeOrder)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTradeOrder_WithBlankSecurity_ShouldReturnBadRequest() throws Exception {
        validTradeOrder.setSecurity("");

        mockMvc.perform(post("/trade/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validTradeOrder)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTradeOrder_WithMissingSide_ShouldReturnBadRequest() throws Exception {
        validTradeOrder.setSide(null);

        mockMvc.perform(post("/trade/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validTradeOrder)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTradeOrder_WithSellSide_ShouldReturnOk() throws Exception {
        validTradeOrder.setSide(TradeSide.Sell);
        when(restTemplate.getForEntity(anyString(), eq(Security.class)))
            .thenReturn(ResponseEntity.ok(validSecurity));
        when(restTemplate.getForEntity(anyString(), eq(Account.class)))
            .thenReturn(ResponseEntity.ok(validAccount));

        mockMvc.perform(post("/trade/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validTradeOrder)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.side").value("Sell"));

        verify(tradePublisher).publish(eq("/trades"), any(TradeOrder.class));
    }
}
