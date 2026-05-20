package gestionAssociations.dto;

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

    Long id;

    String poste;

    String description;

    LocalDate dateDebut;

    LocalDate dateFin;

    boolean actif;

    LocalDateTime dateCreation;

    // Association
    Long associationId;

    String associationName;

    // Membre
    Long memberId;

    String membrePrenom;

    String membreNom;

    String membreEmail;
}
