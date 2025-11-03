package finos.traderx.tradeservice.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotBlank;

public class TradeOrder {

    public String id;
    private String state;
    
    @NotBlank(message = "Security ticker symbol is required")
    private String security;
    
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private Integer quantity;
    
    @NotNull(message = "Account ID is required")
    @Positive(message = "Account ID must be positive")
    private Integer accountId;
    
    @NotNull(message = "Trade side (Buy/Sell) is required")
    private TradeSide side;

    public TradeOrder(){}
    
    public TradeOrder(String id, int accountId, String security, TradeSide side, int quantity) {
        this.accountId = accountId;
        this.security = security;
        this.side = side;
        this.quantity = quantity;
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public String getState() {
        return state;
    }

    public Integer getAccountId() {
        return accountId;
    }

    public String getSecurity() {
        return security;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public TradeSide getSide() {
        return side;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public void setState(String state) {
        this.state = state;
    }
    
    public void setSecurity(String security) {
        this.security = security;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public void setAccountId(Integer accountId) {
        this.accountId = accountId;
    }
    
    public void setSide(TradeSide side) {
        this.side = side;
    }
}
