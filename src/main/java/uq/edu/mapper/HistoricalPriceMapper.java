package uq.edu.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import uq.edu.dto.HistoricalPriceResponseDTO;
import uq.edu.entity.HistoricalPrice;

@Mapper(componentModel = "spring")
public interface HistoricalPriceMapper {

    @Mapping(source = "asset.id", target = "assetId")
    HistoricalPriceResponseDTO toResponseDTO(HistoricalPrice entity);

    @Mapping(source = "assetId", target = "asset.id")
    HistoricalPrice toEntity(HistoricalPriceResponseDTO dto);
    
}
