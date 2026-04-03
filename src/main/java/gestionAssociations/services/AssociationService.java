package gestionAssociations.services;

import gestionAssociations.dto.AssociationDto;
import gestionAssociations.dto.filter.AssociationFilter;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AssociationService {

    AssociationDto createAssociation(@Valid AssociationDto associationDto);

    AssociationDto updateAssociation(Long id, @Valid AssociationDto associationDto);

    AssociationDto getAssociationById(Long id);

    AssociationDto deleteAssociation(Long id);

    Page<AssociationDto> getAssociationsByFilters(AssociationFilter filter, Pageable pageable);
}
