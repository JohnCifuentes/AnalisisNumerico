package uq.edu.sorting;

import uq.edu.dto.HistoricalPriceResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementacion manual de Bitonic Sort para HistoricalPriceResponseDTO.
 */
public class BitonicSort {

    public List<HistoricalPriceResponseDTO> bitonicSort(List<HistoricalPriceResponseDTO> prices) {
        if (prices == null || prices.isEmpty()) {
            return new ArrayList<>();
        }

        List<HistoricalPriceResponseDTO> working = new ArrayList<>(prices);
        int originalSize = working.size();

        int targetSize = nextPowerOfTwo(originalSize);
        HistoricalPriceResponseDTO sentinel = sentinel();

        // Rellena hasta potencia de 2 para aplicar bitonic sort clasico.
        while (working.size() < targetSize) {
            working.add(sentinel);
        }

        bitonicSortRecursive(working, 0, working.size(), true);

        // Elimina los sentinelas y conserva el tamano original.
        List<HistoricalPriceResponseDTO> sorted = new ArrayList<>(originalSize);
        for (HistoricalPriceResponseDTO value : working) {
            if (value != sentinel) {
                sorted.add(value);
                if (sorted.size() == originalSize) {
                    break;
                }
            }
        }

        return sorted;
    }

    private void bitonicSortRecursive(List<HistoricalPriceResponseDTO> a, int low, int count, boolean ascending) {
        if (count <= 1) {
            return;
        }

        int k = count / 2;
        bitonicSortRecursive(a, low, k, true);
        bitonicSortRecursive(a, low + k, k, false);
        bitonicMerge(a, low, count, ascending);
    }

    private void bitonicMerge(List<HistoricalPriceResponseDTO> a, int low, int count, boolean ascending) {
        if (count <= 1) {
            return;
        }

        int k = greatestPowerOfTwoLessThan(count);

        for (int i = low; i < low + count - k; i++) {
            int cmp = compare(a.get(i), a.get(i + k));
            if ((ascending && cmp > 0) || (!ascending && cmp < 0)) {
                Collections.swap(a, i, i + k);
            }
        }

        bitonicMerge(a, low, k, ascending);
        bitonicMerge(a, low + k, count - k, ascending);
    }

    private int nextPowerOfTwo(int n) {
        int p = 1;
        while (p < n) {
            p <<= 1;
        }
        return p;
    }

    private int greatestPowerOfTwoLessThan(int n) {
        int k = 1;
        while ((k << 1) < n) {
            k <<= 1;
        }
        return k;
    }

    private HistoricalPriceResponseDTO sentinel() {
        return HistoricalPriceResponseDTO.builder()
                .timestamp(LocalDateTime.MAX)
                .close(null)
                .build();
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
