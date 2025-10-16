package finos.traderx.positionservice.service;

import java.util.*;
import java.util.stream.Collectors;

import finos.traderx.positionservice.model.*;
import finos.traderx.positionservice.repository.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsService.class);

    @Autowired
    PositionRepository positionRepository;

    @Autowired
    TradeRepository tradeRepository;

    public PortfolioSummary getPortfolioSummary(int accountId) {
        long startTime = System.currentTimeMillis();
        logger.info("Generating portfolio summary for account: {}", accountId);
        
        List<Position> positions = positionRepository.findByAccountId(accountId);
        List<Trade> trades = tradeRepository.findByAccountId(accountId);

        Long totalQuantity = positions.stream()
                .mapToLong(p -> p.getQuantity() != null ? p.getQuantity() : 0)
                .sum();

        Date lastUpdated = positions.stream()
                .map(Position::getUpdated)
                .filter(Objects::nonNull)
                .max(Date::compareTo)
                .orElse(null);

        PortfolioSummary summary = new PortfolioSummary(
                accountId,
                positions.size(),
                trades.size(),
                totalQuantity,
                lastUpdated
        );

        long duration = System.currentTimeMillis() - startTime;
        logger.info("Portfolio summary generated for account {} in {}ms - Positions: {}, Trades: {}", 
                    accountId, duration, positions.size(), trades.size());

        return summary;
    }

    public List<SecurityAnalytics> getSecurityAnalytics(int accountId) {
        long startTime = System.currentTimeMillis();
        logger.info("Generating security analytics for account: {}", accountId);
        
        List<Trade> trades = tradeRepository.findByAccountId(accountId);
        List<Position> positions = positionRepository.findByAccountId(accountId);

        Map<String, Position> positionMap = positions.stream()
                .collect(Collectors.toMap(Position::getSecurity, p -> p));

        Map<String, SecurityAnalytics> analyticsMap = new HashMap<>();

        for (Trade trade : trades) {
            String security = trade.getSecurity();
            SecurityAnalytics analytics = analyticsMap.getOrDefault(security, 
                    new SecurityAnalytics(security, 0, 0, 0, 0));

            if ("BUY".equalsIgnoreCase(trade.getSide())) {
                analytics.setBuyCount(analytics.getBuyCount() + 1);
            } else if ("SELL".equalsIgnoreCase(trade.getSide())) {
                analytics.setSellCount(analytics.getSellCount() + 1);
            }

            Position position = positionMap.get(security);
            if (position != null) {
                analytics.setNetPosition(position.getQuantity());
            }

            analyticsMap.put(security, analytics);
        }

        List<SecurityAnalytics> result = new ArrayList<>(analyticsMap.values());
        
        long duration = System.currentTimeMillis() - startTime;
        logger.info("Security analytics generated for account {} in {}ms - {} securities analyzed", 
                    accountId, duration, result.size());

        return result;
    }

    public Map<String, Object> getOverallAnalytics() {
        long startTime = System.currentTimeMillis();
        logger.info("Generating overall system analytics");
        
        List<Position> allPositions = new ArrayList<>();
        positionRepository.findAll().forEach(allPositions::add);

        List<Trade> allTrades = new ArrayList<>();
        tradeRepository.findAll().forEach(allTrades::add);

        Set<Integer> uniqueAccounts = allPositions.stream()
                .map(Position::getAccountId)
                .collect(Collectors.toSet());

        Set<String> uniqueSecurities = allPositions.stream()
                .map(Position::getSecurity)
                .collect(Collectors.toSet());

        Long totalQuantity = allPositions.stream()
                .mapToLong(p -> p.getQuantity() != null ? p.getQuantity() : 0)
                .sum();

        Map<String, Long> tradesByState = allTrades.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getState() != null ? t.getState() : "UNKNOWN",
                        Collectors.counting()
                ));

        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalAccounts", uniqueAccounts.size());
        analytics.put("totalPositions", allPositions.size());
        analytics.put("totalTrades", allTrades.size());
        analytics.put("uniqueSecurities", uniqueSecurities.size());
        analytics.put("totalQuantity", totalQuantity);
        analytics.put("tradesByState", tradesByState);
        analytics.put("generatedAt", new Date());

        long duration = System.currentTimeMillis() - startTime;
        logger.info("Overall analytics generated in {}ms - Accounts: {}, Positions: {}, Trades: {}", 
                    duration, uniqueAccounts.size(), allPositions.size(), allTrades.size());

        return analytics;
    }
}
