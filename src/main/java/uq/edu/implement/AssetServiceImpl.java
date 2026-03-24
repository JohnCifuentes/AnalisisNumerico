package uq.edu.implement;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uq.edu.dto.AssetResponseDTO;
import uq.edu.entity.Asset;
import uq.edu.mapper.AssetMapper;
import uq.edu.repository.AssetRepository;
import uq.edu.service.AssetService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssetServiceImpl implements AssetService {

    private final AssetRepository assetRepository;
    private final AssetMapper assetMapper;

    @Override
    public AssetResponseDTO create(AssetResponseDTO request) {
        Asset asset = assetMapper.toEntity(request);
        Asset saved = assetRepository.save(asset);
        return assetMapper.toResponseDTO(saved);
    }

    @Override
    public List<AssetResponseDTO> getAll() {
        return assetRepository.findAll()
                .stream()
                .map(assetMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
    
}
