package gestionAssociations.services;

import gestionAssociations.dto.LienPartageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LienPartageService {

    /**
     * Creates a new shared link for a document.
     * The token is generated server-side and the creator is set from the security context.
     *
     * @param dto the shared link data to create
     * @return the created shared link
     */
    LienPartageDto createLien(LienPartageDto dto);

    /**
     * Retrieves a shared link by its ID.
     * Throws an exception if the link is not found.
     *
     * @param id the ID of the shared link
     * @return the shared link found
     */
    LienPartageDto getLienById(Long id);

    /**
     * Retrieves a shared link by its token.
     * Throws an exception if the token is not found or the link is no longer valid.
     *
     * @param token the unique token of the shared link
     * @return the shared link found
     */
    LienPartageDto getLienByToken(String token);

    /**
     * Deletes a shared link by its ID.
     * Throws an exception if the link is not found.
     *
     * @param id the ID of the shared link to delete
     */
    void deleteLien(Long id);

    /**
     * Returns a paginated list of shared links matching the given filter criteria.
     * All filter parameters are optional.
     *
     * @param documentId filter by document ID (optional)
     * @param creeParId  filter by creator user ID (optional)
     * @param actif      filter by active status (optional)
     * @param pageable   pagination and sorting information
     * @return a page of matching shared links
     */
    Page<LienPartageDto> getLiensByFilters(Long documentId, Long creeParId, Boolean actif, Pageable pageable);
}