package finos.traderx.tradeservice.controller;

import finos.traderx.messaging.PubSubException;
import finos.traderx.messaging.Publisher;
import finos.traderx.tradeservice.exceptions.ResourceNotFoundException;
import finos.traderx.tradeservice.model.Account;
import finos.traderx.tradeservice.model.Security;
import finos.traderx.tradeservice.model.TradeOrder;
import finos.traderx.tradeservice.model.TradeSide;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TradeOrderControllerTest {

    @Mock
    private Publisher<TradeOrder> tradePublisher;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private TradeOrderController tradeOrderController;

    private TradeOrder validTradeOrder;
    private Security validSecurity;
    private Account validAccount;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(tradeOrderController, "referenceDataServiceAddress", "http://localhost:18085");
        ReflectionTestUtils.setField(tradeOrderController, "accountServiceAddress", "http://localhost:18088");
        ReflectionTestUtils.setField(tradeOrderController, "restTemplate", restTemplate);

        validTradeOrder = new TradeOrder("TEST-001", 1, "AAPL", TradeSide.Buy, 100);
        validSecurity = new Security("AAPL", "Apple Inc.");
        validAccount = new Account(1, "Test Account");
    }

    @Test
    void testCreateTradeOrder_Success_WhenValidTickerAndAccount() throws PubSubException {
        when(restTemplate.getForEntity(
            eq("http://localhost:18085/stocks/AAPL"),
            eq(Security.class)
        )).thenReturn(ResponseEntity.ok(validSecurity));

        when(restTemplate.getForEntity(
            eq("http://localhost:18088/account/1"),
            eq(Account.class)
        )).thenReturn(ResponseEntity.ok(validAccount));

        doNothing().when(tradePublisher).publish(anyString(), any(TradeOrder.class));

        ResponseEntity<TradeOrder> response = tradeOrderController.createTradeOrder(validTradeOrder);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("AAPL", response.getBody().getSecurity());
        assertEquals(1, response.getBody().getAccountId());

        verify(restTemplate, times(1)).getForEntity(
            eq("http://localhost:18085/stocks/AAPL"),
            eq(Security.class)
        );
        verify(restTemplate, times(1)).getForEntity(
            eq("http://localhost:18088/account/1"),
            eq(Account.class)
        );
        verify(tradePublisher, times(1)).publish(eq("/trades"), eq(validTradeOrder));
    }

    @Test
    void testCreateTradeOrder_ThrowsResourceNotFoundException_WhenInvalidTicker() throws PubSubException {
        when(restTemplate.getForEntity(
            anyString(),
            eq(Security.class)
        )).thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> tradeOrderController.createTradeOrder(validTradeOrder)
        );

        assertTrue(exception.getMessage().contains("AAPL"));
        assertTrue(exception.getMessage().contains("not found in Reference data service"));
        verify(tradePublisher, never()).publish(anyString(), any(TradeOrder.class));
    }

    @Test
    void testCreateTradeOrder_ThrowsResourceNotFoundException_WhenInvalidAccount() throws PubSubException {
        when(restTemplate.getForEntity(
            eq("http://localhost:18085/stocks/AAPL"),
            eq(Security.class)
        )).thenReturn(ResponseEntity.ok(validSecurity));

        when(restTemplate.getForEntity(
            eq("http://localhost:18088/account/1"),
            eq(Account.class)
        )).thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> tradeOrderController.createTradeOrder(validTradeOrder)
        );

        assertTrue(exception.getMessage().contains("1"));
        assertTrue(exception.getMessage().contains("not found in Account service"));
        verify(tradePublisher, never()).publish(anyString(), any(TradeOrder.class));
    }

    @Test
    void testCreateTradeOrder_ThrowsRuntimeException_WhenPublishFails() throws PubSubException {
        when(restTemplate.getForEntity(
            eq("http://localhost:18085/stocks/AAPL"),
            eq(Security.class)
        )).thenReturn(ResponseEntity.ok(validSecurity));

        when(restTemplate.getForEntity(
            eq("http://localhost:18088/account/1"),
            eq(Account.class)
        )).thenReturn(ResponseEntity.ok(validAccount));

        doThrow(new PubSubException("Connection failed"))
            .when(tradePublisher).publish(anyString(), any(TradeOrder.class));

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> tradeOrderController.createTradeOrder(validTradeOrder)
        );

        assertEquals("Failed to publish trade order", exception.getMessage());
        assertTrue(exception.getCause() instanceof PubSubException);
    }

    @Test
    void testCreateTradeOrder_ValidatesTickerBeforeAccount() {
        when(restTemplate.getForEntity(
            anyString(),
            eq(Security.class)
        )).thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        assertThrows(
            ResourceNotFoundException.class,
            () -> tradeOrderController.createTradeOrder(validTradeOrder)
        );

        verify(restTemplate, times(1)).getForEntity(
            contains("/stocks/"),
            eq(Security.class)
        );
        verify(restTemplate, never()).getForEntity(
            contains("/account/"),
            eq(Account.class)
        );
    }

    @Test
    void testCreateTradeOrder_HandlesMultipleTickers() throws PubSubException {
        String[] tickers = {"AAPL", "GOOGL", "MSFT", "AMZN"};

        for (String ticker : tickers) {
            Security security = new Security(ticker, ticker + " Company");

            when(restTemplate.getForEntity(
                eq("http://localhost:18085/stocks/" + ticker),
                eq(Security.class)
            )).thenReturn(ResponseEntity.ok(security));
        }

        when(restTemplate.getForEntity(
            eq("http://localhost:18088/account/1"),
            eq(Account.class)
        )).thenReturn(ResponseEntity.ok(validAccount));

        doNothing().when(tradePublisher).publish(anyString(), any(TradeOrder.class));

        for (String ticker : tickers) {
            TradeOrder order = new TradeOrder("TEST-" + ticker, 1, ticker, TradeSide.Buy, 100);

            ResponseEntity<TradeOrder> response = tradeOrderController.createTradeOrder(order);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(ticker, response.getBody().getSecurity());
        }

        verify(tradePublisher, times(4)).publish(eq("/trades"), any(TradeOrder.class));
    }

    @Test
    void testCreateTradeOrder_HandlesMultipleAccounts() throws PubSubException {
        int[] accountIds = {1, 2, 3, 4, 5};

        when(restTemplate.getForEntity(
            eq("http://localhost:18085/stocks/AAPL"),
            eq(Security.class)
        )).thenReturn(ResponseEntity.ok(validSecurity));

        for (int accountId : accountIds) {
            Account account = new Account(accountId, "Account " + accountId);

            when(restTemplate.getForEntity(
                eq("http://localhost:18088/account/" + accountId),
                eq(Account.class)
            )).thenReturn(ResponseEntity.ok(account));
        }

        doNothing().when(tradePublisher).publish(anyString(), any(TradeOrder.class));

        for (int accountId : accountIds) {
            TradeOrder order = new TradeOrder("TEST-" + accountId, accountId, "AAPL", TradeSide.Sell, 50);

            ResponseEntity<TradeOrder> response = tradeOrderController.createTradeOrder(order);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(accountId, response.getBody().getAccountId());
        }

        verify(tradePublisher, times(5)).publish(eq("/trades"), any(TradeOrder.class));
    }

    @Test
    void testCreateTradeOrder_HandlesServerErrorFromReferenceDataService() throws PubSubException {
        when(restTemplate.getForEntity(
            anyString(),
            eq(Security.class)
        )).thenThrow(new HttpClientErrorException(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThrows(
            ResourceNotFoundException.class,
            () -> tradeOrderController.createTradeOrder(validTradeOrder)
        );

        verify(tradePublisher, never()).publish(anyString(), any(TradeOrder.class));
    }

    @Test
    void testCreateTradeOrder_HandlesServerErrorFromAccountService() throws PubSubException {
        when(restTemplate.getForEntity(
            eq("http://localhost:18085/stocks/AAPL"),
            eq(Security.class)
        )).thenReturn(ResponseEntity.ok(validSecurity));

        when(restTemplate.getForEntity(
            anyString(),
            eq(Account.class)
        )).thenThrow(new HttpClientErrorException(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThrows(
            ResourceNotFoundException.class,
            () -> tradeOrderController.createTradeOrder(validTradeOrder)
        );

        verify(tradePublisher, never()).publish(anyString(), any(TradeOrder.class));
    }
}
