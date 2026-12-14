package gestionAssociations.dto.filter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class EmailEnvoyeFilter {

    private String nomExpediteur;

    private String destinataire;

    private String sujet;

    private LocalDateTime dateEnvoiFrom;

    private LocalDateTime dateEnvoiTo;

    private Long associationId;

    private Set<Long> associationIds;

    private String statutEnvoi;
}