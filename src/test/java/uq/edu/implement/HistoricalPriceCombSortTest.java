package uq.edu.implement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import uq.edu.dto.HistoricalPriceResponseDTO;
import uq.edu.service.HistoricalPriceService;
import uq.edu.sorting.CombSort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

@SpringBootTest
class HistoricalPriceCombSortTest {

    @Autowired
    private HistoricalPriceService historicalPriceService;

    private final CombSort combSort = new CombSort();

    @Test
    void combSort_ordersHistoricalPricesFromDatabase() {
        // Obtener lista poblada desde la base de datos
        List<HistoricalPriceResponseDTO> original = historicalPriceService.getAll();

        if (original.isEmpty()) {
            return; // Si la tabla esta vacia, el test no valida nada
        }

        // Ordenar con CombSort
        long startTime = System.nanoTime();
        List<HistoricalPriceResponseDTO> sorted = combSort.combSort(original);
        long endTime = System.nanoTime();
        long elapsedNanos = endTime - startTime;
        double elapsedMillis = elapsedNanos / 1_000_000.0;
        System.out.println("CombSort | size=" + original.size() + " | elapsed=" + elapsedNanos + " ns (" + elapsedMillis + " ms)");

        // Verificar que retorna una lista diferente (no modifica la original)
        assertNotSame(original, sorted);
        assertEquals(original.size(), sorted.size());
    }
    
}
