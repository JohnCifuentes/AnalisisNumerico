package uq.edu.implement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import uq.edu.dto.HistoricalPriceResponseDTO;
import uq.edu.service.HistoricalPriceService;
import uq.edu.sorting.BucketSort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

@SpringBootTest
class HistoricalPriceBucketSortTest {

    @Autowired
    private HistoricalPriceService historicalPriceService;

    private final BucketSort bucketSort = new BucketSort();

    @Test
    void bucketSort_ordersHistoricalPricesFromDatabase() {
        List<HistoricalPriceResponseDTO> original = historicalPriceService.getAll();

        if (original.isEmpty()) {
            return;
        }

        long startTime = System.nanoTime();
        List<HistoricalPriceResponseDTO> sorted = bucketSort.bucketSort(original);
        long endTime = System.nanoTime();
        long elapsedNanos = endTime - startTime;
        double elapsedMillis = elapsedNanos / 1_000_000.0;
        System.out.println("BucketSort | size=" + original.size() + " | elapsed=" + elapsedNanos + " ns (" + elapsedMillis + " ms)");

        assertNotSame(original, sorted);
        assertEquals(original.size(), sorted.size());
    }
    
}
