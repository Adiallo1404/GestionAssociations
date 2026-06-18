package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import gestionAssociations.enums.StatutProjet;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjetDto {

    private Long id;

    @NotBlank(message = "Project name is required")
    private String nom;

    private String description;

    @NotNull(message = "Status is required")
    private StatutProjet statut;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    private BigDecimal budget;

    private String devise;

    // Set automatically by the server on creation — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dateCreation;

    @NotNull(message = "Association ID is required")
    private Long associationId;

    // Populated from the association entity — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String associationName;

    private Long chefDeProjetId;

    // Populated from the member entity — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String chefDeProjetPrenom;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String chefDeProjetNom;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String chefDeProjetEmail;

    // Computed server-side from project expenses — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private BigDecimal totalDepenses;

    // Sub-resources managed via their own endpoints — returned in responses only
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<DepenseProjetDto> depenses;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<PartenaireProjetDto> partenaires;
}