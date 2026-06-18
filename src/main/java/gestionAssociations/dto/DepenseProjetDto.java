package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepenseProjetDto {

    private Long id;

    @NotBlank(message = "Label is required")
    private String libelle;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private BigDecimal montant;

    private LocalDate dateDepense;

    private String description;

    // Set automatically by the server on creation — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dateCreation;

    @NotNull(message = "Project ID is required")
    private Long projetId;

    // Populated from the project entity — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String projetNom;
}