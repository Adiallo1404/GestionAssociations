package gestionAssociations.services;

import gestionAssociations.dto.MemberDto;
import gestionAssociations.dto.filter.MemberFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MemberService {

    /**
     * Creates a new member and associates it with the given association.
     * Access is restricted to admins of the target association and super admins.
     *
     * @param dto the member data to create
     * @return the created member
     */
    MemberDto createMember(MemberDto dto);

    /**
     * Updates an existing member by its ID.
     * Access is restricted to admins of the member's association and super admins.
     *
     * @param id  the ID of the member to update
     * @param dto the updated member data
     * @return the updated member
     */
    MemberDto updateMember(Long id, MemberDto dto);

    /**
     * Retrieves a member by its ID.
     * Access is restricted based on the caller's role and association membership.
     *
     * @param id the ID of the member
     * @return the member found
     */
    MemberDto getMemberById(Long id);

    /**
     * Retrieves a member by its email address.
     * Throws an exception if no member is found with the given email.
     *
     * @param email the email address of the member
     * @return the member found
     */
    MemberDto getMemberByEmail(String email);

    /**
     * Deletes a member by its ID.
     * Access is restricted to admins of the member's association and super admins.
     *
     * @param id the ID of the member to delete
     */
    void deleteMember(Long id);

    /**
     * Returns a paginated list of members matching the given filter criteria.
     * Results are automatically scoped to the caller's associations based on their role.
     *
     * @param filter   the filter criteria (all fields optional)
     * @param pageable pagination and sorting information
     * @return a page of matching members
     */
    Page<MemberDto> getMembersByFilters(MemberFilter filter, Pageable pageable);
}