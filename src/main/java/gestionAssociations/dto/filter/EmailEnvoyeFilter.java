package gestionAssociations.dto.filter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailEnvoyeFilter {

    private String nomExpediteur;

    private String destinataire;

    private String sujet;

    // Filter by send date range
    private LocalDateTime dateEnvoiFrom;

    private LocalDateTime dateEnvoiTo;

    private Long associationId;

    private String statutEnvoi;
}