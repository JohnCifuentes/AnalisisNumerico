package uq.edu.service;

import uq.edu.dto.AssetResponseDTO;

import java.util.List;

public interface AssetService {

    AssetResponseDTO create(AssetResponseDTO request);

    List<AssetResponseDTO> getAll();
    
}
