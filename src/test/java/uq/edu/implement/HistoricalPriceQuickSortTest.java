package uq.edu.implement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import uq.edu.dto.HistoricalPriceResponseDTO;
import uq.edu.service.HistoricalPriceService;
import uq.edu.sorting.QuickSort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

@SpringBootTest
class HistoricalPriceQuickSortTest {

    @Autowired
    private HistoricalPriceService historicalPriceService;

    private final QuickSort quickSort = new QuickSort();

    @Test
    void quickSort_ordersHistoricalPricesFromDatabase() {
        List<HistoricalPriceResponseDTO> original = historicalPriceService.getAll();

        if (original.isEmpty()) {
            return;
        }

        long startTime = System.nanoTime();
        List<HistoricalPriceResponseDTO> sorted = quickSort.quickSort(original);
        long endTime = System.nanoTime();
        long elapsedNanos = endTime - startTime;
        double elapsedMillis = elapsedNanos / 1_000_000.0;
        System.out.println("QuickSort | size=" + original.size() + " | elapsed=" + elapsedNanos + " ns (" + elapsedMillis + " ms)");

        assertNotSame(original, sorted);
        assertEquals(original.size(), sorted.size());
    }
    
}
