package gestionAssociations.dto.filter;

import gestionAssociations.enums.StatutProjet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjetFilter {

    private String nom;

    private StatutProjet statut;

    private Long associationId;

    private Long chefDeProjetId;

    // Used for multi-association admins — restricts results to the user's own associations
    private Set<Long> associationIds;
}