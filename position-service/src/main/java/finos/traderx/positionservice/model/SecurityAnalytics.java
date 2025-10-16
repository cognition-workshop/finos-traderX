package finos.traderx.positionservice.model;

public class SecurityAnalytics {

    private String security;
    private Integer totalQuantity;
    private Integer buyCount;
    private Integer sellCount;
    private Integer netPosition;

    public SecurityAnalytics() {
    }

    public SecurityAnalytics(String security, Integer totalQuantity, Integer buyCount, Integer sellCount, Integer netPosition) {
        this.security = security;
        this.totalQuantity = totalQuantity;
        this.buyCount = buyCount;
        this.sellCount = sellCount;
        this.netPosition = netPosition;
    }

    public String getSecurity() {
        return security;
    }

    public void setSecurity(String security) {
        this.security = security;
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public Integer getBuyCount() {
        return buyCount;
    }

    public void setBuyCount(Integer buyCount) {
        this.buyCount = buyCount;
    }

    public Integer getSellCount() {
        return sellCount;
    }

    public void setSellCount(Integer sellCount) {
        this.sellCount = sellCount;
    }

    public Integer getNetPosition() {
        return netPosition;
    }

    public void setNetPosition(Integer netPosition) {
        this.netPosition = netPosition;
    }
}
