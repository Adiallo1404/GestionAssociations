package gestionAssociations.services;

import gestionAssociations.dto.LienPartageDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LienPartageService {

    LienPartageDto createLien(@Valid LienPartageDto lienPartageDto);

    LienPartageDto getLienById(Long id);

    LienPartageDto getLienByToken(String token);

    LienPartageDto deleteLien(Long id);

    Page<LienPartageDto> getLiensByFilters(Long documentId, Long creeParId, Boolean actif, Pageable pageable);
}
