package gestionAssociations.dto;

import gestionAssociations.enums.StatutProjet;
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

    Long id;
    String nom;
    String description;
    StatutProjet statut;
    LocalDate dateDebut;
    LocalDate dateFin;
    BigDecimal budget;
    String devise;
    LocalDateTime dateCreation;

    // Association
    Long associationId;
    String associationName;

    // Chef de projet
    Long chefDeProjetId;
    String chefDeProjetPrenom;
    String chefDeProjetNom;
    String chefDeProjetEmail;

    // Calcul total dépenses
    BigDecimal totalDepenses;

    // Relations
    List<DepenseProjetDto> depenses;
    List<PartenaireProjetDto> partenaires;

}
