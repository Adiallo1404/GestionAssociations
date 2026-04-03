package gestionAssociations.services;

import gestionAssociations.dto.CotisationDto;
import gestionAssociations.dto.filter.CotisationFilter;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CotisationService {

    CotisationDto createCotisation(@Valid CotisationDto cotisationDto);

    CotisationDto updateCotisation(Long id, @Valid CotisationDto cotisationDto);

    CotisationDto getCotisationById(Long id);

    CotisationDto deleteCotisation(Long id);

    Page<CotisationDto> getCotisationsByFilters(CotisationFilter filter, Pageable pageable);

}
