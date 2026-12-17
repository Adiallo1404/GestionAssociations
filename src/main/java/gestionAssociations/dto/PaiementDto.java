package gestionAssociations.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaiementDto {

    private Long id;

    private Long associationId;

    private Long cotisationId;

    private BigDecimal montantOriginal;

    private String deviseOriginale;

    private String deviseReference;

    private BigDecimal tauxChange;

    private BigDecimal montantConverti;

    private BigDecimal fraisTransfert;

    private BigDecimal montantNetRecu;

    private BigDecimal montantImpute;

    private String deviseCotisation;

    private String referencePaiement;

    private String sourceTaux;

    private LocalDateTime datePaiement;

    private LocalDateTime dateCreation;
}