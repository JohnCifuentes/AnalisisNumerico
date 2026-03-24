package uq.edu.mapper;

import org.mapstruct.Mapper;
import uq.edu.dto.AssetResponseDTO;
import uq.edu.entity.Asset;

@Mapper(componentModel = "spring")
public interface AssetMapper {

    AssetResponseDTO toResponseDTO(Asset asset);

    Asset toEntity(AssetResponseDTO dto);
    
}
