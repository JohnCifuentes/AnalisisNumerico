package uq.edu.implement;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uq.edu.dto.HistoricalPriceResponseDTO;
import uq.edu.entity.HistoricalPrice;
import uq.edu.mapper.HistoricalPriceMapper;
import uq.edu.repository.HistoricalPriceRepository;
import uq.edu.service.HistoricalPriceService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HistoricalPriceServiceImpl implements HistoricalPriceService {

    private final HistoricalPriceRepository historicalPriceRepository;
    private final HistoricalPriceMapper historicalPriceMapper;

    @Override
    public HistoricalPriceResponseDTO create(HistoricalPriceResponseDTO request) {
        HistoricalPrice entity = historicalPriceMapper.toEntity(request);
        HistoricalPrice saved = historicalPriceRepository.save(entity);
        return historicalPriceMapper.toResponseDTO(saved);
    }

    @Override
    public List<HistoricalPriceResponseDTO> getAll() {
        return historicalPriceRepository.findAll()
                .stream()
                .map(historicalPriceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
    
}
