package uq.edu.sorting;

import uq.edu.dto.HistoricalPriceResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementacion manual de Selection Sort para HistoricalPriceResponseDTO.
 * Criterio: timestamp ascendente; si empata, close ascendente (null al final).
 */
public class SelectionSort {

    /**
     * Ordena una lista sin modificar la lista original.
     */
    public List<HistoricalPriceResponseDTO> selectionSort(List<HistoricalPriceResponseDTO> prices) {
        if (prices == null || prices.isEmpty()) {
            return new ArrayList<>();
        }

        // Se ordena sobre una copia para no modificar la lista original.
        List<HistoricalPriceResponseDTO> sorted = new ArrayList<>(prices);
        int n = sorted.size();

        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;

            // Busca el menor elemento del segmento no ordenado [i, n).
            for (int j = i + 1; j < n; j++) {
                if (compare(sorted.get(j), sorted.get(minIndex)) < 0) {
                    minIndex = j;
                }
            }

            if (minIndex != i) {
                Collections.swap(sorted, i, minIndex);
            }
        }

        return sorted;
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
