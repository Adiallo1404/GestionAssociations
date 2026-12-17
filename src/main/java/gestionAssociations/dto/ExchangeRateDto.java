package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeRateDto {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$")
    private String sourceCurrency;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$")
    private String targetCurrency;

    @NotNull
    @DecimalMin(value = "0", inclusive = false)
    @Digits(integer = 12, fraction = 12)
    private BigDecimal rate;

    @NotNull
    private LocalDateTime effectiveAt;

    @NotBlank
    @Size(max = 100)
    private String source;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime createdAt;
}