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
public class PositionService {

	private static final Logger logger = LoggerFactory.getLogger(PositionService.class);

	@Autowired
	PositionRepository positionRepository;

	public List<Position> getAllPositions() {
		long startTime = System.currentTimeMillis();
		logger.info("Fetching all positions from database");
		
		List<Position> positions = new ArrayList<Position>();
		this.positionRepository.findAll().forEach(account -> positions.add(account));
		
		long duration = System.currentTimeMillis() - startTime;
		logger.info("Retrieved {} positions in {}ms", positions.size(), duration);
		
		return positions;
	}

	public List<Position> getPositionsByAccountID(int id) {
		long startTime = System.currentTimeMillis();
		logger.info("Fetching positions for account ID: {}", id);
		
		List<Position> positions = this.positionRepository.findByAccountId(id);
		
		long duration = System.currentTimeMillis() - startTime;
		logger.info("Retrieved {} positions for account {} in {}ms", positions.size(), id, duration);
		
		return positions;
	}

}
