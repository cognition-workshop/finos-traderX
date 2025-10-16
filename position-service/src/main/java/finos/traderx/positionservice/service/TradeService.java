package finos.traderx.positionservice.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import finos.traderx.positionservice.model.*;
import finos.traderx.positionservice.repository.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TradeService {

	private static final Logger logger = LoggerFactory.getLogger(TradeService.class);

	@Autowired
	TradeRepository tradeRepository;

	public List<Trade> getAllTrades() {
		long startTime = System.currentTimeMillis();
		logger.info("Fetching all trades from database");
		
		List<Trade> trades = new ArrayList<Trade>();
		this.tradeRepository.findAll().forEach(trade -> trades.add(trade));
		
		long duration = System.currentTimeMillis() - startTime;
		logger.info("Retrieved {} trades in {}ms", trades.size(), duration);
		
		return trades;
	}

	public List<Trade> getTradesByAccountID(int id) {
		long startTime = System.currentTimeMillis();
		logger.info("Fetching trades for account ID: {}", id);
		
		List<Trade> trades = this.tradeRepository.findByAccountId(id);
		
		long duration = System.currentTimeMillis() - startTime;
		logger.info("Retrieved {} trades for account {} in {}ms", trades.size(), id, duration);
		
		return trades;
	}

}
