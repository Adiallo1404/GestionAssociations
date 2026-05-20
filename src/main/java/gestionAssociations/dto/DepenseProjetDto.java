package gestionAssociations.dto;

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

    Long id;
    String libelle;
    BigDecimal montant;
    LocalDate dateDepense;
    String description;
    LocalDateTime dateCreation;

    // Projet
    Long projetId;
    String projetNom;

}
