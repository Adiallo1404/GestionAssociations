package gestionAssociations.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaiementRequestDto {

    @NotNull
    @Positive
    private Long cotisationId;

    @NotNull
    @DecimalMin(value = "0", inclusive = false)
    @Digits(integer = 15, fraction = 4)
    private BigDecimal montantOriginal;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$")
    private String deviseOriginale;

    @DecimalMin(value = "0", inclusive = false)
    @Digits(integer = 12, fraction = 12)
    private BigDecimal tauxChange;

    @DecimalMin("0")
    @Digits(integer = 15, fraction = 4)
    @Builder.Default
    private BigDecimal fraisTransfert = BigDecimal.ZERO;

    @NotBlank
    @Size(max = 100)
    private String referencePaiement;

    @Size(max = 100)
    private String sourceTaux;

    @NotNull
    @PastOrPresent
    private LocalDateTime datePaiement;
}