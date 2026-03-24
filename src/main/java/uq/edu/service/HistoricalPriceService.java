package uq.edu.service;

import uq.edu.dto.HistoricalPriceResponseDTO;

import java.util.List;

public interface HistoricalPriceService {

    HistoricalPriceResponseDTO create(HistoricalPriceResponseDTO request);

    List<HistoricalPriceResponseDTO> getAll();
    
}
