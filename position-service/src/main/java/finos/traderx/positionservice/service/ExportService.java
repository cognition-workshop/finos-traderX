package finos.traderx.positionservice.service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import finos.traderx.positionservice.model.Position;
import finos.traderx.positionservice.model.Trade;
import finos.traderx.positionservice.repository.PositionRepository;
import finos.traderx.positionservice.repository.TradeRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ExportService {

    private static final Logger logger = LoggerFactory.getLogger(ExportService.class);
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Autowired
    PositionRepository positionRepository;

    @Autowired
    TradeRepository tradeRepository;

    public String exportPositionsToCSV(Integer accountId, Date startDate, Date endDate) {
        long startTime = System.currentTimeMillis();
        logger.info("Exporting positions to CSV - Account: {}, Date range: {} to {}", 
                    accountId, startDate, endDate);

        List<Position> positions;
        if (accountId != null) {
            positions = positionRepository.findByAccountId(accountId);
        } else {
            positions = (List<Position>) positionRepository.findAll();
        }

        positions = filterPositionsByDate(positions, startDate, endDate);

        StringBuilder csv = new StringBuilder();
        csv.append("Account ID,Security,Quantity,Last Updated\n");

        for (Position position : positions) {
            csv.append(position.getAccountId()).append(",");
            csv.append(escapeCSV(position.getSecurity())).append(",");
            csv.append(position.getQuantity()).append(",");
            csv.append(position.getUpdated() != null ? dateFormat.format(position.getUpdated()) : "").append("\n");
        }

        long duration = System.currentTimeMillis() - startTime;
        logger.info("Exported {} positions to CSV in {}ms", positions.size(), duration);

        return csv.toString();
    }

    public String exportTradesToCSV(Integer accountId, Date startDate, Date endDate) {
        long startTime = System.currentTimeMillis();
        logger.info("Exporting trades to CSV - Account: {}, Date range: {} to {}", 
                    accountId, startDate, endDate);

        List<Trade> trades;
        if (accountId != null) {
            trades = tradeRepository.findByAccountId(accountId);
        } else {
            trades = (List<Trade>) tradeRepository.findAll();
        }

        trades = filterTradesByDate(trades, startDate, endDate);

        StringBuilder csv = new StringBuilder();
        csv.append("Trade ID,Account ID,Security,Side,Quantity,State,Created,Updated\n");

        for (Trade trade : trades) {
            csv.append(escapeCSV(trade.getId())).append(",");
            csv.append(trade.getAccountId()).append(",");
            csv.append(escapeCSV(trade.getSecurity())).append(",");
            csv.append(escapeCSV(trade.getSide())).append(",");
            csv.append(trade.getQuantity()).append(",");
            csv.append(escapeCSV(trade.getState())).append(",");
            csv.append(trade.getCreated() != null ? dateFormat.format(trade.getCreated()) : "").append(",");
            csv.append(trade.getUpdated() != null ? dateFormat.format(trade.getUpdated()) : "").append("\n");
        }

        long duration = System.currentTimeMillis() - startTime;
        logger.info("Exported {} trades to CSV in {}ms", trades.size(), duration);

        return csv.toString();
    }

    private List<Position> filterPositionsByDate(List<Position> positions, Date startDate, Date endDate) {
        return positions.stream()
                .filter(p -> {
                    if (p.getUpdated() == null) return true;
                    if (startDate != null && p.getUpdated().before(startDate)) return false;
                    if (endDate != null && p.getUpdated().after(endDate)) return false;
                    return true;
                })
                .collect(Collectors.toList());
    }

    private List<Trade> filterTradesByDate(List<Trade> trades, Date startDate, Date endDate) {
        return trades.stream()
                .filter(t -> {
                    Date tradeDate = t.getCreated() != null ? t.getCreated() : t.getUpdated();
                    if (tradeDate == null) return true;
                    if (startDate != null && tradeDate.before(startDate)) return false;
                    if (endDate != null && tradeDate.after(endDate)) return false;
                    return true;
                })
                .collect(Collectors.toList());
    }

    private String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
