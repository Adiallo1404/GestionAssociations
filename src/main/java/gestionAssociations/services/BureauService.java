package gestionAssociations.services;

import gestionAssociations.dto.BureauDto;
import jakarta.validation.Valid;

import java.util.List;

public interface BureauService {

    // CRUD de base
    BureauDto createBureau(@Valid BureauDto bureauDto);

    BureauDto updateBureau(Long id, @Valid BureauDto bureauDto);

    BureauDto getBureauById(Long id);

    BureauDto deleteBureau(Long id);

    // Lecture par association
    List<BureauDto> getBureauByAssociation(Long associationId);

    List<BureauDto> getBureauActifByAssociation(Long associationId);

    // Lecture par membre
    List<BureauDto> getBureauByMembre(Long memberId);

    // Gestion du statut
    BureauDto cloturerBureau(Long id);
}