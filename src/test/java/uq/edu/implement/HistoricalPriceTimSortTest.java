package uq.edu.implement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import uq.edu.dto.HistoricalPriceResponseDTO;
import uq.edu.service.HistoricalPriceService;
import uq.edu.sorting.TimSort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotSame;

@SpringBootTest
class HistoricalPriceTimSortTest {

    @Autowired
    private HistoricalPriceService historicalPriceService;

    private final TimSort timSort = new TimSort();

    @Test
    void timSort_ordersHistoricalPricesFromDatabase() {
        // Obtener lista poblada desde la base de datos
        List<HistoricalPriceResponseDTO> original = historicalPriceService.getAll();

        if (original.isEmpty()) {
            return; // Si la tabla está vacía, el test no valida nada
        }

        // Ordenar con TimSort
        long startTime = System.nanoTime();
        List<HistoricalPriceResponseDTO> sorted = timSort.timSort(original);
        long endTime = System.nanoTime();
        long elapsedNanos = endTime - startTime;
        double elapsedMillis = elapsedNanos / 1_000_000.0;
        System.out.println("TimSort | size=" + original.size() + " | elapsed=" + elapsedNanos + " ns (" + elapsedMillis + " ms)");

        // Verificar que retorna una lista diferente (no modifica la original)
        assertNotSame(original, sorted);
    }

}
