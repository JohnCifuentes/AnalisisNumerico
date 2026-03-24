package uq.edu.implement;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import uq.edu.dto.AssetResponseDTO;
import uq.edu.dto.HistoricalPriceResponseDTO;
import uq.edu.dto.YahooFinanceResponse;
import uq.edu.dto.YahooFinanceResponse.AdjCloseWrapper;
import uq.edu.dto.YahooFinanceResponse.Quote;
import uq.edu.service.AssetService;
import uq.edu.service.HistoricalPriceService;
import uq.edu.service.YahooFinanceService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class YahooFinanceServiceImpl implements YahooFinanceService {

    private static final String YAHOO_API_URL =
            "https://query1.finance.yahoo.com/v8/finance/chart/{symbol}?interval=1d&range=5y";

    private static final String[] SYMBOLS = {
            "EC", "UBER", "BBVA", "CIB", "AVAL", "AAPL", "MSFT", "GOOGL", "AMZN", "TSLA",
            "JPM", "XOM", "NVDA", "VOO", "SPY", "QQQ", "IWM", "EEM", "GLD", "XLF"
    };

    private final RestTemplate restTemplate;
    private final AssetService assetService;
    private final HistoricalPriceService historicalPriceService;

    @Override
    @Transactional
    public void syncAsset(String symbol) {
        YahooFinanceResponse response =
                restTemplate.getForObject(YAHOO_API_URL, YahooFinanceResponse.class, symbol);

        if (response == null
                || response.getChart() == null
                || response.getChart().getResult() == null
                || response.getChart().getResult().isEmpty()) {
            throw new RuntimeException("No data returned from Yahoo Finance for symbol: " + symbol);
        }

        YahooFinanceResponse.Result result = response.getChart().getResult().get(0);
        YahooFinanceResponse.Meta meta = result.getMeta();

        // 1. Guardar el Asset
        AssetResponseDTO assetDTO = AssetResponseDTO.builder()
                .symbol(meta.getSymbol())
                .currency(meta.getCurrency())
                .exchangeName(meta.getExchangeName())
                .instrumentType(meta.getInstrumentType())
                .timezone(meta.getTimezone())
                .gmtoffset(meta.getGmtoffset())
                .regularMarketPrice(meta.getRegularMarketPrice())
                .build();

        AssetResponseDTO savedAsset = assetService.create(assetDTO);

        // 2. Guardar precios históricos
        List<Long> timestamps = result.getTimestamp();
        if (timestamps == null || timestamps.isEmpty()) {
            return;
        }

        Quote quote = result.getIndicators().getQuote().get(0);

        List<AdjCloseWrapper> adjCloseWrappers = result.getIndicators().getAdjclose();
        List<BigDecimal> adjCloseList = (adjCloseWrappers != null && !adjCloseWrappers.isEmpty())
                ? adjCloseWrappers.get(0).getAdjclose()
                : null;

        for (int i = 0; i < timestamps.size(); i++) {
            LocalDateTime timestamp = LocalDateTime.ofEpochSecond(timestamps.get(i), 0, ZoneOffset.UTC);

            HistoricalPriceResponseDTO priceDTO = HistoricalPriceResponseDTO.builder()
                    .assetId(savedAsset.getId())
                    .timestamp(timestamp)
                    .open(safeGet(quote.getOpen(), i))
                    .high(safeGet(quote.getHigh(), i))
                    .low(safeGet(quote.getLow(), i))
                    .close(safeGet(quote.getClose(), i))
                    .adjClose(safeGet(adjCloseList, i))
                    .volume(safeGetLong(quote.getVolume(), i))
                    .build();

            historicalPriceService.create(priceDTO);
        }
    }

    @Transactional
    public void syncAllAssets() {
        for (String symbol : SYMBOLS) {
            try {
                syncAsset(symbol);
            } catch (Exception e) {
                // Log y continua con el siguiente símbolo
                System.err.println("Error sincronizando símbolo: " + symbol + " - " + e.getMessage());
            }
        }
    }

    private BigDecimal safeGet(List<BigDecimal> list, int index) {
        if (list == null || index >= list.size()) return null;
        return list.get(index);
    }

    private Long safeGetLong(List<Long> list, int index) {
        if (list == null || index >= list.size()) return null;
        return list.get(index);
    }
    
}
