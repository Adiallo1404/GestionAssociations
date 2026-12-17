package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.AssociationFilter;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.QAssociationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface AssociationRepository extends JpaRepository<AssociationEntity, Long>,
        QuerydslPredicateExecutor<AssociationEntity> {

    boolean existsByParentAssociationId(Long parentAssociationId);

    @Query("SELECT a.id FROM AssociationEntity a WHERE a.parentAssociationId = :parentId ORDER BY a.id")
    List<Long> findChildIds(@Param("parentId") Long parentId);

    Optional<AssociationEntity> findByName(String name);
    List<AssociationEntity> findByCity(String city);
    List<AssociationEntity> findByNameContainingIgnoreCase(String name);
    boolean existsByName(String name);

    /**
     * Checks if a user is a member of a given association.
     * Used in access control to verify that an admin belongs to the target association.
     *
     * @param associationId the ID of the association
     * @param userId        the ID of the user
     * @return true if the user belongs to the association, false otherwise
     */
    boolean existsByIdAndUserAssociationRolesUserId(Long associationId, Long userId);

    /**
     * Returns the IDs of all associations the given user belongs to.
     * Used to restrict filter results to the user's own associations.
     *
     * @param userId the ID of the user
     * @return set of association IDs
     */
    @Query("SELECT a.id FROM AssociationEntity a JOIN a.userAssociationRoles uar WHERE uar.user.id = :userId")
    Set<Long> findIdsByUserId(@Param("userId") Long userId);

    /**
     * Returns a paginated list of associations matching the given filter criteria.
     * All filter fields are optional — only non-null/non-blank values are applied.
     *
     * @param filter   the filter criteria (must not be null)
     * @param pageable pagination and sorting information
     * @return a page of matching associations
     */
    default Page<AssociationEntity> findAllByFilters(@NonNull AssociationFilter filter,
                                                     @NonNull Pageable pageable) {

        QAssociationEntity assoc = QAssociationEntity.associationEntity;
        BooleanBuilder builder = new BooleanBuilder();

        // Filter by name (case-insensitive partial match)
        if (filter.getName() != null && !filter.getName().isBlank()) {
            builder.and(assoc.name.containsIgnoreCase(filter.getName()));
        }

        // Filter by city (case-insensitive partial match)
        if (filter.getCity() != null && !filter.getCity().isBlank()) {
            builder.and(assoc.city.containsIgnoreCase(filter.getCity()));
        }

        if (filter.getParentAssociationId() != null) {
            builder.and(assoc.parentAssociationId.eq(filter.getParentAssociationId()));
        }

        // Filter by creation date range
        if (filter.getDateCreationFrom() != null) {
            builder.and(assoc.dateCreation.goe(filter.getDateCreationFrom()));
        }
        if (filter.getDateCreationTo() != null) {
            builder.and(assoc.dateCreation.loe(filter.getDateCreationTo()));
        }

        // Filter by userId — restricts results to associations the user belongs to
        if (filter.getUserId() != null) {
            builder.and(assoc.userAssociationRoles.any().user.id.eq(filter.getUserId()));
        }

        return this.findAll(builder, pageable);
    }
}