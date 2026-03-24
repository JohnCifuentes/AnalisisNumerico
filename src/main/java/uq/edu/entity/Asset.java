package uq.edu.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "assets", schema = "public")
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String symbol;

    @Column(length = 10)
    private String currency;

    @Column(name = "exchange_name", length = 50)
    private String exchangeName;

    @Column(name = "instrument_type", length = 20)
    private String instrumentType;

    @Column(length = 50)
    private String timezone;

    private Integer gmtoffset;

    @Column(name = "regular_market_price", precision = 12, scale = 4)
    private BigDecimal regularMarketPrice;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
    
}
