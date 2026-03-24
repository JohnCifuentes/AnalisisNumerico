package uq.edu.sorting;

import uq.edu.dto.HistoricalPriceResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion de Pigeonhole Sort adaptado para HistoricalPriceResponseDTO.
 * Usa huecos por timestamp distinto (comprimidos) y ordena por close dentro de cada hueco.
 */
public class PigeonholeSort {

    public List<HistoricalPriceResponseDTO> pigeonholeSort(List<HistoricalPriceResponseDTO> prices) {
        if (prices == null || prices.isEmpty()) {
            return new ArrayList<>();
        }

        // 1) Construir lista de timestamps unicos (huecos) ordenada manualmente.
        List<Long> uniqueTimestamps = new ArrayList<>();
        for (HistoricalPriceResponseDTO price : prices) {
            long key = toEpochSeconds(price);
            int index = lowerBound(uniqueTimestamps, key);
            if (index == uniqueTimestamps.size() || !uniqueTimestamps.get(index).equals(key)) {
                uniqueTimestamps.add(index, key);
            }
        }

        // 2) Crear huecos para cada timestamp unico.
        List<List<HistoricalPriceResponseDTO>> holes = new ArrayList<>(uniqueTimestamps.size());
        for (int i = 0; i < uniqueTimestamps.size(); i++) {
            holes.add(new ArrayList<>());
        }

        // 3) Distribuir elementos en su hueco.
        for (HistoricalPriceResponseDTO price : prices) {
            long key = toEpochSeconds(price);
            int holeIndex = lowerBound(uniqueTimestamps, key);
            holes.get(holeIndex).add(price);
        }

        // 4) Ordenar cada hueco por close y concatenar en orden de timestamp.
        List<HistoricalPriceResponseDTO> sorted = new ArrayList<>(prices.size());
        for (List<HistoricalPriceResponseDTO> hole : holes) {
            insertionSortByClose(hole);
            sorted.addAll(hole);
        }

        return sorted;
    }

    private int lowerBound(List<Long> sortedValues, long target) {
        int left = 0;
        int right = sortedValues.size();

        while (left < right) {
            int mid = (left + right) >>> 1;
            if (sortedValues.get(mid) < target) {
                left = mid + 1;
            } else {
                right = mid;
            }
        }

        return left;
    }

    private void insertionSortByClose(List<HistoricalPriceResponseDTO> values) {
        for (int i = 1; i < values.size(); i++) {
            HistoricalPriceResponseDTO pivot = values.get(i);
            int j = i - 1;

            while (j >= 0 && compare(values.get(j), pivot) > 0) {
                values.set(j + 1, values.get(j));
                j--;
            }
            values.set(j + 1, pivot);
        }
    }

    private long toEpochSeconds(HistoricalPriceResponseDTO value) {
        return value.getTimestamp().toEpochSecond(ZoneOffset.UTC);
    }

    // timestamp asc; empate close asc (null al final)
    private int compare(HistoricalPriceResponseDTO left, HistoricalPriceResponseDTO right) {
        LocalDateTime leftTimestamp = left.getTimestamp();
        LocalDateTime rightTimestamp = right.getTimestamp();

        int byTimestamp = leftTimestamp.compareTo(rightTimestamp);
        if (byTimestamp != 0) {
            return byTimestamp;
        }

        BigDecimal leftClose = left.getClose();
        BigDecimal rightClose = right.getClose();

        if (leftClose == null && rightClose == null) {
            return 0;
        }
        if (leftClose == null) {
            return 1;
        }
        if (rightClose == null) {
            return -1;
        }

        return leftClose.compareTo(rightClose);
    }
}
