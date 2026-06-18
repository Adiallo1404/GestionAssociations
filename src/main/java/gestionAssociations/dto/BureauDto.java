package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BureauDto {

    private Long id;

    @NotBlank(message = "Position is required")
    private String poste;

    private String description;

    @NotNull(message = "Start date is required")
    private LocalDate dateDebut;

    private LocalDate dateFin;

    private boolean actif;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dateCreation;

    // Association details
    private Long associationId;
    private String associationName;

    // Member details
    private Long memberId;
    private String membrePrenom;
    private String membreNom;
    private String membreEmail;

    // Validates that dateFin, if set, is strictly after dateDebut
    @AssertTrue(message = "End date must be after start date")
    private boolean isDateFinValid() {
        return dateFin == null || dateDebut == null || dateFin.isAfter(dateDebut);
    }
}