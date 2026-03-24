package uq.edu.sorting;

import uq.edu.dto.HistoricalPriceResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion manual de Bucket Sort para HistoricalPriceResponseDTO.
 */
public class BucketSort {

    public List<HistoricalPriceResponseDTO> bucketSort(List<HistoricalPriceResponseDTO> prices) {
        if (prices == null || prices.isEmpty()) {
            return new ArrayList<>();
        }

        List<HistoricalPriceResponseDTO> sorted = new ArrayList<>(prices);
        int n = sorted.size();

        long minTs = toEpochSeconds(sorted.get(0));
        long maxTs = minTs;

        for (int i = 1; i < n; i++) {
            long ts = toEpochSeconds(sorted.get(i));
            if (ts < minTs) {
                minTs = ts;
            }
            if (ts > maxTs) {
                maxTs = ts;
            }
        }

        int bucketCount = Math.max(1, (int) Math.sqrt(n));
        List<List<HistoricalPriceResponseDTO>> buckets = new ArrayList<>(bucketCount);
        for (int i = 0; i < bucketCount; i++) {
            buckets.add(new ArrayList<>());
        }

        long range = Math.max(1L, maxTs - minTs + 1);

        // Distribuye por timestamp en buckets.
        for (HistoricalPriceResponseDTO price : sorted) {
            long normalized = toEpochSeconds(price) - minTs;
            int index = (int) ((normalized * bucketCount) / range);
            if (index >= bucketCount) {
                index = bucketCount - 1;
            }
            buckets.get(index).add(price);
        }

        // Ordena cada bucket con insertion sort manual y concatena.
        List<HistoricalPriceResponseDTO> output = new ArrayList<>(n);
        for (List<HistoricalPriceResponseDTO> bucket : buckets) {
            insertionSort(bucket);
            output.addAll(bucket);
        }

        return output;
    }

    private void insertionSort(List<HistoricalPriceResponseDTO> bucket) {
        for (int i = 1; i < bucket.size(); i++) {
            HistoricalPriceResponseDTO pivot = bucket.get(i);
            int j = i - 1;

            while (j >= 0 && compare(bucket.get(j), pivot) > 0) {
                bucket.set(j + 1, bucket.get(j));
                j--;
            }

            bucket.set(j + 1, pivot);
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
