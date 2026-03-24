package uq.edu.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetResponseDTO {

    private Long id;
    private String symbol;
    private String currency;
    private String exchangeName;
    private String instrumentType;
    private String timezone;
    private Integer gmtoffset;
    private BigDecimal regularMarketPrice;
    private LocalDateTime createdAt;
    
}
