package uq.edu.sorting;

import uq.edu.dto.HistoricalPriceResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementacion manual de QuickSort para HistoricalPriceResponseDTO.
 */
public class QuickSort {

    public List<HistoricalPriceResponseDTO> quickSort(List<HistoricalPriceResponseDTO> prices) {
        if (prices == null || prices.isEmpty()) {
            return new ArrayList<>();
        }

        List<HistoricalPriceResponseDTO> sorted = new ArrayList<>(prices);
        quickSortRecursive(sorted, 0, sorted.size() - 1);
        return sorted;
    }

    private void quickSortRecursive(List<HistoricalPriceResponseDTO> a, int low, int high) {
        if (low >= high) {
            return;
        }

        int pivotIndex = partition(a, low, high);
        quickSortRecursive(a, low, pivotIndex - 1);
        quickSortRecursive(a, pivotIndex + 1, high);
    }

    private int partition(List<HistoricalPriceResponseDTO> a, int low, int high) {
        HistoricalPriceResponseDTO pivot = a.get(high);
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (compare(a.get(j), pivot) <= 0) {
                i++;
                Collections.swap(a, i, j);
            }
        }

        Collections.swap(a, i + 1, high);
        return i + 1;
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
