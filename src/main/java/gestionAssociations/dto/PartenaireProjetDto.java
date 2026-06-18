package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import gestionAssociations.enums.TypePartenaire;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartenaireProjetDto {

    // Read-only: set by the server on creation
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    private TypePartenaire type;

    private String description;

    private String contact;

    // Read-only: automatically set by the server on creation
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dateCreation;

    @NotNull(message = "L'identifiant du projet est obligatoire")
    private Long projetId;

    // Read-only: populated by the server from the project entity
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String projetNom;
}