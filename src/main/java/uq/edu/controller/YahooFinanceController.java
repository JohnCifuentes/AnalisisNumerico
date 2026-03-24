package uq.edu.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uq.edu.service.YahooFinanceService;

@RestController
@RequestMapping("/api/yahoo-finance")
@RequiredArgsConstructor
public class YahooFinanceController {

    private final YahooFinanceService yahooFinanceService;

    @PostMapping("/sync/{symbol}")
    public ResponseEntity<String> sync(@PathVariable String symbol) {
        yahooFinanceService.syncAsset(symbol);
        return ResponseEntity.ok("Asset and historical prices for '" + symbol + "' saved successfully.");
    }

    @PostMapping("/sync-all")
    public ResponseEntity<String> syncAll() {
        yahooFinanceService.syncAllAssets();
        return ResponseEntity.ok("All assets and historical prices synchronized successfully.");
    }

}
