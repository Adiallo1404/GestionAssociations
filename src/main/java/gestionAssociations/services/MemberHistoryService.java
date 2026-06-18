package gestionAssociations.services;

import gestionAssociations.dto.MemberHistoryDto;
import gestionAssociations.dto.filter.MemberHistoryFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MemberHistoryService {

    /**
     * Records a new status change for a member.
     * The author is automatically set from the security context.
     *
     * @param dto the history entry data to create
     * @return the created history entry
     */
    MemberHistoryDto createHistory(MemberHistoryDto dto);

    /**
     * Retrieves a history entry by its ID.
     * Throws an exception if the entry is not found.
     *
     * @param id the ID of the history entry
     * @return the history entry found
     */
    MemberHistoryDto getHistoryById(Long id);

    /**
     * Deletes a history entry by its ID.
     * Access is restricted to super admins only.
     *
     * @param id the ID of the history entry to delete
     */
    void deleteHistory(Long id);

    /**
     * Returns a paginated list of history entries matching the given filter criteria.
     * Results are automatically scoped to the caller's associations based on their role.
     *
     * @param filter   the filter criteria (all fields optional)
     * @param pageable pagination and sorting information
     * @return a page of matching history entries
     */
    Page<MemberHistoryDto> getHistoriesByFilters(MemberHistoryFilter filter, Pageable pageable);
}