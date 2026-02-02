package finos.traderx.tradeservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Trade order representing a request to buy or sell a security")
public class TradeOrder {

    @Schema(description = "Unique identifier for the trade order", example = "TRD-001", accessMode = Schema.AccessMode.READ_ONLY)
    public String id;

    @Schema(description = "Current state of the trade order (e.g., New, Processing, Executed)", example = "New", accessMode = Schema.AccessMode.READ_ONLY)
    private String state;

    @NotBlank(message = "Security ticker is required")
    @Size(min = 1, max = 10, message = "Security ticker must be between 1 and 10 characters")
    @Schema(description = "Security ticker symbol to trade", example = "AAPL", requiredMode = Schema.RequiredMode.REQUIRED)
    private String security;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be a positive number")
    @Schema(description = "Number of shares to trade", example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer quantity;

    @NotNull(message = "Account ID is required")
    @Positive(message = "Account ID must be a positive number")
    @Schema(description = "Trading account ID to execute the trade on", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer accountId;

    @NotNull(message = "Trade side is required")
    @Schema(description = "Side of the trade (Buy or Sell)", example = "Buy", requiredMode = Schema.RequiredMode.REQUIRED)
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
}
