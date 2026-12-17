package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
@Table(
        name = "exchange_rates",
        indexes = {
                @Index(
                        name = "idx_exchange_rate_lookup",
                        columnList = "source_currency,target_currency,effective_at"
                )
        }
)
public class ExchangeRateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$")
    @Column(name = "source_currency", nullable = false,
            length = 3, updatable = false)
    private String sourceCurrency;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$")
    @Column(name = "target_currency", nullable = false,
            length = 3, updatable = false)
    private String targetCurrency;

    @NotNull
    @DecimalMin(value = "0", inclusive = false)
    @Column(nullable = false, precision = 24,
            scale = 12, updatable = false)
    private BigDecimal rate;

    @NotNull
    @Column(name = "effective_at", nullable = false,
            updatable = false)
    private LocalDateTime effectiveAt;

    @NotBlank
    @Column(nullable = false, length = 100,
            updatable = false)
    private String source;

    @CreatedDate
    @Column(name = "created_at", nullable = false,
            updatable = false)
    private LocalDateTime createdAt;
}