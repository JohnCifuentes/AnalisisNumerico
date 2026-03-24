package uq.edu.sorting;

import uq.edu.dto.HistoricalPriceResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion manual de Binary Insertion Sort para HistoricalPriceResponseDTO.
 */
public class BinaryInsertionSort {

    public List<HistoricalPriceResponseDTO> binaryInsertionSort(List<HistoricalPriceResponseDTO> prices) {
        if (prices == null || prices.isEmpty()) {
            return new ArrayList<>();
        }

        List<HistoricalPriceResponseDTO> sorted = new ArrayList<>(prices);

        for (int i = 1; i < sorted.size(); i++) {
            HistoricalPriceResponseDTO pivot = sorted.get(i);

            int left = 0;
            int right = i;
            while (left < right) {
                int mid = (left + right) >>> 1;
                if (compare(pivot, sorted.get(mid)) < 0) {
                    right = mid;
                } else {
                    left = mid + 1;
                }
            }

            for (int j = i; j > left; j--) {
                sorted.set(j, sorted.get(j - 1));
            }
            sorted.set(left, pivot);
        }

        return sorted;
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
