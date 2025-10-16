package finos.traderx.positionservice.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import finos.traderx.positionservice.model.PortfolioSummary;
import finos.traderx.positionservice.model.SecurityAnalytics;
import finos.traderx.positionservice.service.AnalyticsService;

@CrossOrigin("*")
@RestController
@RequestMapping(value="/analytics", produces="application/json")
public class AnalyticsController {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsController.class);

    @Autowired
    AnalyticsService analyticsService;

    @GetMapping("/portfolio-summary/{accountId}")
    public ResponseEntity<PortfolioSummary> getPortfolioSummary(@PathVariable int accountId) {
        logger.info("Request received for portfolio summary - Account ID: {}", accountId);
        
        if (accountId <= 0) {
            logger.warn("Invalid account ID received: {}", accountId);
            return ResponseEntity.badRequest().build();
        }
        
        PortfolioSummary summary = this.analyticsService.getPortfolioSummary(accountId);
        logger.debug("Portfolio summary returned for account {}: {} positions, {} trades", 
                     accountId, summary.getTotalPositions(), summary.getTotalTrades());
        
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/security-analytics/{accountId}")
    public ResponseEntity<List<SecurityAnalytics>> getSecurityAnalytics(@PathVariable int accountId) {
        logger.info("Request received for security analytics - Account ID: {}", accountId);
        
        if (accountId <= 0) {
            logger.warn("Invalid account ID received: {}", accountId);
            return ResponseEntity.badRequest().build();
        }
        
        List<SecurityAnalytics> analytics = this.analyticsService.getSecurityAnalytics(accountId);
        logger.debug("Security analytics returned for account {}: {} securities", accountId, analytics.size());
        
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/overall")
    public ResponseEntity<Map<String, Object>> getOverallAnalytics() {
        logger.info("Request received for overall system analytics");
        
        Map<String, Object> analytics = this.analyticsService.getOverallAnalytics();
        logger.debug("Overall analytics returned: {} total accounts, {} total positions", 
                     analytics.get("totalAccounts"), analytics.get("totalPositions"));
        
        return ResponseEntity.ok(analytics);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleError(Exception e) {
        logger.error("Error processing analytics request: {}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error processing analytics: " + e.getMessage());
    }
}
