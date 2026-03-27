package uq.edu.sorting;

import org.junit.jupiter.api.Test;
import uq.edu.dto.HistoricalPriceResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TopVolumePigeonholeSortTest {

    private final TopVolumePigeonholeSort sort = new TopVolumePigeonholeSort();

    @Test
    void topFifteenHighestVolumeAscending_selectsTopAndReturnsAscendingOrder() {
        List<HistoricalPriceResponseDTO> input = new ArrayList<>();
        LocalDateTime base = LocalDateTime.of(2025, 1, 1, 0, 0);

        for (int i = 1; i <= 20; i++) {
            input.add(HistoricalPriceResponseDTO.builder()
                    .id((long) i)
                    .assetId(1L)
                    .timestamp(base.plusDays(i))
                    .close(BigDecimal.valueOf(100 + i))
                    .volume(i * 100L)
                    .build());
        }

        // Registro invalido que debe ignorarse por no tener volumen.
        input.add(HistoricalPriceResponseDTO.builder()
                .id(999L)
                .assetId(1L)
                .timestamp(base.plusDays(50))
                .close(BigDecimal.valueOf(999))
                .volume(null)
                .build());

        List<HistoricalPriceResponseDTO> result = sort.topFifteenHighestVolumeAscending(input);

        assertEquals(15, result.size());
        assertEquals(600L, result.get(0).getVolume());
        assertEquals(2000L, result.get(result.size() - 1).getVolume());

        for (int i = 1; i < result.size(); i++) {
            long previous = result.get(i - 1).getVolume();
            long current = result.get(i).getVolume();
            assertTrue(previous <= current);
        }
    }
}