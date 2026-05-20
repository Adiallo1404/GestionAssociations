package gestionAssociations.dto;


import gestionAssociations.enums.TypePartenaire;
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

    Long id;
    String nom;
    TypePartenaire type;
    String description;
    String contact;
    LocalDateTime dateCreation;

    // Projet
    Long projetId;
    String projetNom;


}
