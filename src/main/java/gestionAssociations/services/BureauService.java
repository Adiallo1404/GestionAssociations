package gestionAssociations.services;

import gestionAssociations.dto.BureauDto;

import java.util.List;

public interface BureauService {

    // Core CRUD

    /**
     * Creates a new bureau entry for a given association and member.
     * Throws an exception if the member already holds an active position in the association.
     *
     * @param bureauDto the bureau data to create
     * @return the created bureau entry
     */
    BureauDto createBureau(BureauDto bureauDto);

    /**
     * Updates an existing bureau entry by its ID.
     * Throws an exception if no bureau entry is found for the given ID.
     *
     * @param id        the ID of the bureau entry to update
     * @param bureauDto the updated bureau data
     * @return the updated bureau entry
     */
    BureauDto updateBureau(Long id, BureauDto bureauDto);

    /**
     * Retrieves a bureau entry by its ID.
     * Throws an exception if no bureau entry is found for the given ID.
     *
     * @param id the ID of the bureau entry
     * @return the bureau entry found
     */
    BureauDto getBureauById(Long id);

    /**
     * Deletes a bureau entry by its ID.
     * Throws an exception if no bureau entry is found for the given ID.
     *
     * @param id the ID of the bureau entry to delete
     */
    void deleteBureau(Long id);

    // Read by association

    /**
     * Returns all bureau entries for a given association, including inactive ones.
     *
     * @param associationId the ID of the association
     * @return list of bureau entries
     */
    List<BureauDto> getBureauByAssociation(Long associationId);

    /**
     * Returns only the active bureau entries for a given association.
     *
     * @param associationId the ID of the association
     * @return list of active bureau entries
     */
    List<BureauDto> getBureauActifByAssociation(Long associationId);

    // Read by member

    /**
     * Returns all bureau entries held by a given member, including inactive ones.
     *
     * @param memberId the ID of the member
     * @return list of bureau entries
     */
    List<BureauDto> getBureauByMembre(Long memberId);

    // Status management

    /**
     * Closes an active bureau entry by setting its end date to today and marking it inactive.
     * Throws an exception if no bureau entry is found for the given ID.
     *
     * @param id the ID of the bureau entry to close
     * @return the updated bureau entry
     */
    BureauDto closeBureau(Long id);
}