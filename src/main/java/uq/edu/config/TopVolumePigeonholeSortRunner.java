package uq.edu.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import uq.edu.dto.HistoricalPriceResponseDTO;
import uq.edu.service.HistoricalPriceService;
import uq.edu.sorting.TopVolumePigeonholeSort;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TopVolumePigeonholeSortRunner implements CommandLineRunner {

    private final HistoricalPriceService historicalPriceService;
    private final TopVolumePigeonholeSort topVolumePigeonholeSort = new TopVolumePigeonholeSort();

    @Override
    public void run(String... args) {
        List<HistoricalPriceResponseDTO> allPrices = historicalPriceService.getAll();
        List<HistoricalPriceResponseDTO> topFifteen = topVolumePigeonholeSort.topFifteenHighestVolumeAscending(allPrices);

        System.out.println("================ TOP 15 VOLUMEN (ASC) - PIGEONHOLE ================");

        if (topFifteen.isEmpty()) {
            System.out.println("No hay datos historicos disponibles para calcular el top 15 por volumen.");
            System.out.println("====================================================================");
            return;
        }

        int index = 1;
        for (HistoricalPriceResponseDTO item : topFifteen) {
            System.out.println(index
                    + ". timestamp=" + item.getTimestamp()
                    + " | assetId=" + item.getAssetId()
                    + " | volume=" + item.getVolume()
                    + " | close=" + item.getClose());
            index++;
        }

        System.out.println("====================================================================");
    }
}