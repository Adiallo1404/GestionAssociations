package gestionAssociations.services;

import gestionAssociations.dto.AssociationDto;
import gestionAssociations.dto.filter.AssociationFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AssociationService {
    /**
     * Creates a new association.
     *
     * @param associationDto the association data to create
     * @return the created association
     */
    AssociationDto createAssociation(AssociationDto associationDto);

    /**
     * Updates an existing association by its ID.
     * Throws an exception if no association is found for the given ID.
     *
     * @param id             the ID of the association to update
     * @param associationDto the updated association data
     * @return the updated association
     */
    AssociationDto updateAssociation(Long id, AssociationDto associationDto);

    /**
     * Retrieves an association by its ID.
     * Throws an exception if no association is found for the given ID.
     *
     * @param id the ID of the association
     * @return the association found
     */
    AssociationDto getAssociationById(Long id);

    /**
     * Deletes an association by its ID.
     * Throws an exception if no association is found for the given ID.
     *
     * @param id the ID of the association to delete
     */
    void deleteAssociation(Long id);

    /**
     * Returns a paginated list of associations matching the given filter criteria.
     *
     * @param filter   the filter criteria
     * @param pageable pagination and sorting information
     * @return a page of matching associations
     */
    Page<AssociationDto> getAssociationsByFilters(AssociationFilter filter, Pageable pageable);
}
