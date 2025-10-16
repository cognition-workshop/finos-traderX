package finos.traderx.positionservice.model;

import java.util.Date;

public class PortfolioSummary {

    private Integer accountId;
    private Integer totalPositions;
    private Integer totalTrades;
    private Long totalQuantity;
    private Date lastUpdated;

    public PortfolioSummary() {
    }

    public PortfolioSummary(Integer accountId, Integer totalPositions, Integer totalTrades, Long totalQuantity, Date lastUpdated) {
        this.accountId = accountId;
        this.totalPositions = totalPositions;
        this.totalTrades = totalTrades;
        this.totalQuantity = totalQuantity;
        this.lastUpdated = lastUpdated;
    }

    public Integer getAccountId() {
        return accountId;
    }

    public void setAccountId(Integer accountId) {
        this.accountId = accountId;
    }

    public Integer getTotalPositions() {
        return totalPositions;
    }

    public void setTotalPositions(Integer totalPositions) {
        this.totalPositions = totalPositions;
    }

    public Integer getTotalTrades() {
        return totalTrades;
    }

    public void setTotalTrades(Integer totalTrades) {
        this.totalTrades = totalTrades;
    }

    public Long getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Long totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public Date getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Date lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
