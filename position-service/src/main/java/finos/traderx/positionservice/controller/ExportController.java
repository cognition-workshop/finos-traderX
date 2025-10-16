package finos.traderx.positionservice.controller;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import finos.traderx.positionservice.service.ExportService;

@CrossOrigin("*")
@RestController
@RequestMapping(value="/export")
public class ExportController {

    private static final Logger logger = LoggerFactory.getLogger(ExportController.class);
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    @Autowired
    ExportService exportService;

    @GetMapping(value = "/positions", produces = "text/csv")
    public ResponseEntity<String> exportPositions(
            @RequestParam(required = false) Integer accountId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        logger.info("Export positions request - Account: {}, StartDate: {}, EndDate: {}", 
                    accountId, startDate, endDate);

        try {
            Date start = startDate != null ? dateFormat.parse(startDate) : null;
            Date end = endDate != null ? dateFormat.parse(endDate) : null;

            String csv = exportService.exportPositionsToCSV(accountId, start, end);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            headers.setContentDispositionFormData("attachment", "positions_export.csv");

            logger.info("Successfully exported positions - {} bytes", csv.length());
            return new ResponseEntity<>(csv, headers, HttpStatus.OK);

        } catch (ParseException e) {
            logger.error("Invalid date format. Use yyyy-MM-dd: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body("Invalid date format. Use yyyy-MM-dd");
        }
    }

    @GetMapping(value = "/trades", produces = "text/csv")
    public ResponseEntity<String> exportTrades(
            @RequestParam(required = false) Integer accountId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        logger.info("Export trades request - Account: {}, StartDate: {}, EndDate: {}", 
                    accountId, startDate, endDate);

        try {
            Date start = startDate != null ? dateFormat.parse(startDate) : null;
            Date end = endDate != null ? dateFormat.parse(endDate) : null;

            String csv = exportService.exportTradesToCSV(accountId, start, end);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            headers.setContentDispositionFormData("attachment", "trades_export.csv");

            logger.info("Successfully exported trades - {} bytes", csv.length());
            return new ResponseEntity<>(csv, headers, HttpStatus.OK);

        } catch (ParseException e) {
            logger.error("Invalid date format. Use yyyy-MM-dd: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body("Invalid date format. Use yyyy-MM-dd");
        }
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleError(Exception e) {
        logger.error("Error during export: {}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Export error: " + e.getMessage());
    }
}
