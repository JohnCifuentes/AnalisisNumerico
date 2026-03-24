package uq.edu.sorting;

import uq.edu.dto.HistoricalPriceResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementacion manual de HeapSort para HistoricalPriceResponseDTO.
 */
public class HeapSort {

    public List<HistoricalPriceResponseDTO> heapSort(List<HistoricalPriceResponseDTO> prices) {
        if (prices == null || prices.isEmpty()) {
            return new ArrayList<>();
        }

        List<HistoricalPriceResponseDTO> sorted = new ArrayList<>(prices);
        int n = sorted.size();

        // Construye max-heap.
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(sorted, n, i);
        }

        // Extrae el maximo al final y re-heapifica.
        for (int end = n - 1; end > 0; end--) {
            Collections.swap(sorted, 0, end);
            heapify(sorted, end, 0);
        }

        return sorted;
    }

    private void heapify(List<HistoricalPriceResponseDTO> a, int heapSize, int root) {
        int largest = root;
        int left = 2 * root + 1;
        int right = 2 * root + 2;

        if (left < heapSize && compare(a.get(left), a.get(largest)) > 0) {
            largest = left;
        }

        if (right < heapSize && compare(a.get(right), a.get(largest)) > 0) {
            largest = right;
        }

        if (largest != root) {
            Collections.swap(a, root, largest);
            heapify(a, heapSize, largest);
        }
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
