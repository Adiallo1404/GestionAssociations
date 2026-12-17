package gestionAssociations.services;

import gestionAssociations.dto.PaiementDto;
import gestionAssociations.dto.PaiementRequestDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaiementService {

    PaiementDto createPaiement(
            Long associationId,
            @NotNull @Valid PaiementRequestDto dto
    );

    PaiementDto getPaiementById(
            Long associationId,
            Long paiementId
    );

    Page<PaiementDto> getPaiementsByAssociation(
            Long associationId,
            Pageable pageable
    );

    Page<PaiementDto> getPaiementsByCotisation(
            Long associationId,
            Long cotisationId,
            Pageable pageable
    );
}