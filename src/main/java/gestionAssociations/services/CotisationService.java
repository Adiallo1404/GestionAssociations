package gestionAssociations.services;

import gestionAssociations.dto.CotisationDto;
import gestionAssociations.dto.MembreCotisationStatusDto;
import gestionAssociations.dto.filter.CotisationFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface CotisationService {

    /**
     * Creates a new contribution for a member in an association.
     * Throws an exception if a contribution already exists for the same member and period.
     *
     * @param dto the contribution data to create
     * @return the created contribution
     */
    CotisationDto createCotisation(CotisationDto dto);

    /**
     * Updates an existing contribution by its ID.
     * Throws an exception if the contribution is not found.
     *
     * @param id  the ID of the contribution to update
     * @param dto the updated contribution data
     * @return the updated contribution
     */
    CotisationDto updateCotisation(Long id, CotisationDto dto);

    /**
     * Retrieves a contribution by its ID.
     * Throws an exception if the contribution is not found.
     *
     * @param id the ID of the contribution
     * @return the contribution found
     */
    CotisationDto getCotisationById(Long id);

    /**
     * Deletes a contribution by its ID.
     * Throws an exception if the contribution is not found.
     *
     * @param id the ID of the contribution to delete
     */
    void deleteCotisation(Long id);

    /**
     * Returns a paginated list of contributions matching the given filter criteria.
     *
     * @param filter   the filter criteria
     * @param pageable pagination and sorting information
     * @return a page of matching contributions
     */
    Page<CotisationDto> getCotisationsByFilters(CotisationFilter filter, Pageable pageable);

    /**
     * Returns the contribution status for each member of an association over a given period.
     * Used to track who has paid, who is late, and who has not yet contributed.
     *
     * @param associationId the ID of the association
     * @param debut         the start date of the period
     * @param fin           the end date of the period
     * @return list of member contribution statuses
     */
    List<MembreCotisationStatusDto> getSuiviCotisationsParAssociation(Long associationId, LocalDate debut, LocalDate fin);

    /**
     * Returns the list of members who have not contributed for a given association and period.
     *
     * @param associationId the ID of the association
     * @param debut         the start date of the period
     * @param fin           the end date of the period
     * @return list of non-contributing members with their status
     */
    List<MembreCotisationStatusDto> getMembresNonCotisants(Long associationId, LocalDate debut, LocalDate fin);
}