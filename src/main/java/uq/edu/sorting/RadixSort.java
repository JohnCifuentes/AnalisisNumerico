package uq.edu.sorting;

import uq.edu.dto.HistoricalPriceResponseDTO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion de Radix Sort adaptado para HistoricalPriceResponseDTO.
 * Estrategia: orden estable por close y luego por timestamp.
 */
public class RadixSort {

    public List<HistoricalPriceResponseDTO> radixSort(List<HistoricalPriceResponseDTO> prices) {
        if (prices == null || prices.isEmpty()) {
            return new ArrayList<>();
        }

        List<HistoricalPriceResponseDTO> sorted = new ArrayList<>(prices);

        // Orden estable por close (clave secundaria).
        lsdRadixSortByKey(sorted, this::closeKey);

        // Orden estable por timestamp (clave primaria).
        lsdRadixSortByKey(sorted, this::timestampKey);

        return sorted;
    }

    private void lsdRadixSortByKey(List<HistoricalPriceResponseDTO> values, KeyExtractor extractor) {
        if (values.size() < 2) {
            return;
        }

        long minKey = extractor.extract(values.get(0));
        long maxKey = minKey;

        for (int i = 1; i < values.size(); i++) {
            long key = extractor.extract(values.get(i));
            if (key < minKey) {
                minKey = key;
            }
            if (key > maxKey) {
                maxKey = key;
            }
        }

        long offset = minKey < 0 ? -minKey : 0;
        long maxShifted = maxKey + offset;

        List<HistoricalPriceResponseDTO> output = new ArrayList<>(values);

        long exp = 1;
        while (maxShifted / exp > 0) {
            int[] count = new int[10];

            for (HistoricalPriceResponseDTO value : values) {
                long shifted = extractor.extract(value) + offset;
                int digit = (int) ((shifted / exp) % 10);
                count[digit]++;
            }

            for (int i = 1; i < 10; i++) {
                count[i] += count[i - 1];
            }

            for (int i = values.size() - 1; i >= 0; i--) {
                HistoricalPriceResponseDTO value = values.get(i);
                long shifted = extractor.extract(value) + offset;
                int digit = (int) ((shifted / exp) % 10);
                int position = --count[digit];
                output.set(position, value);
            }

            for (int i = 0; i < values.size(); i++) {
                values.set(i, output.get(i));
            }

            exp *= 10;
        }
    }

    private long timestampKey(HistoricalPriceResponseDTO value) {
        return value.getTimestamp().toEpochSecond(ZoneOffset.UTC);
    }

    private long closeKey(HistoricalPriceResponseDTO value) {
        BigDecimal close = value.getClose();
        if (close == null) {
            return Long.MAX_VALUE / 4;
        }

        // Escala fija para preservar 4 decimales en clave entera.
        return close
                .setScale(4, RoundingMode.HALF_UP)
                .movePointRight(4)
                .longValue();
    }

    private interface KeyExtractor {
        long extract(HistoricalPriceResponseDTO value);
    }
}
