package uq.edu.sorting;

import uq.edu.dto.HistoricalPriceResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementacion manual de Comb Sort para HistoricalPriceResponseDTO.
 * Criterio: timestamp ascendente; si empata, close ascendente (null al final).
 */
public class CombSort {

    private static final double SHRINK_FACTOR = 1.3;

    /**
     * Ordena una lista sin modificar la lista original.
     */
    public List<HistoricalPriceResponseDTO> combSort(List<HistoricalPriceResponseDTO> prices) {
        if (prices == null || prices.isEmpty()) {
            return new ArrayList<>();
        }

        // Se ordena sobre una copia para mantener inmutable la lista de entrada.
        List<HistoricalPriceResponseDTO> sorted = new ArrayList<>(prices);

        int gap = sorted.size();
        boolean swapped = true;

        // El algoritmo termina cuando gap llega a 1 y en una pasada completa no hay intercambios.
        while (gap > 1 || swapped) {
            gap = nextGap(gap);
            swapped = false;

            for (int i = 0; i + gap < sorted.size(); i++) {
                int j = i + gap;
                if (compare(sorted.get(i), sorted.get(j)) > 0) {
                    Collections.swap(sorted, i, j);
                    swapped = true;
                }
            }
        }

        return sorted;
    }

    private int nextGap(int currentGap) {
        int nextGap = (int) (currentGap / SHRINK_FACTOR);
        return Math.max(nextGap, 1);
    }

    /**
     * 1) timestamp ascendente
     * 2) close ascendente (null al final)
     */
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