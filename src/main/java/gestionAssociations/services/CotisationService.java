package gestionAssociations.services;

import gestionAssociations.dto.CotisationDto;
import gestionAssociations.dto.filter.CotisationFilter;
import gestionAssociations.dto.MembreCotisationStatusDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface CotisationService {

    CotisationDto createCotisation(@Valid CotisationDto cotisationDto);

    CotisationDto updateCotisation(Long id, @Valid CotisationDto cotisationDto);

    CotisationDto getCotisationById(Long id);

    CotisationDto deleteCotisation(Long id);

    Page<CotisationDto> getCotisationsByFilters(CotisationFilter filter, Pageable pageable);

    List<MembreCotisationStatusDto> getSuiviCotisationsParAssociation( Long associationId, LocalDate debut, LocalDate fin);

    List<MembreCotisationStatusDto> getMembresNonCotisants( Long associationId, LocalDate debut, LocalDate fin);

}
