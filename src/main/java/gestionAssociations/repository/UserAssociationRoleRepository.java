package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.entity.QUserAssociationRoleEntity;
import gestionAssociations.entity.UserAssociationRoleEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserAssociationRoleRepository extends JpaRepository<UserAssociationRoleEntity, Long>,
        QuerydslPredicateExecutor<UserAssociationRoleEntity> {

    List<UserAssociationRoleEntity> findByUserId(Long userId);

    List<UserAssociationRoleEntity> findByAssociationId(Long associationId);

    /**
     * Returns the role assignment for a given user and association.
     *
     * @param userId        the ID of the user
     * @param associationId the ID of the association
     * @return the role assignment if it exists
     */
    Optional<UserAssociationRoleEntity> findByUserIdAndAssociationId(Long userId, Long associationId);

    boolean existsByUserIdAndAssociationId(Long userId, Long associationId);

    /**
     * Returns a paginated list of role assignments matching the given criteria.
     * All parameters are optional — only non-null values are applied as filters.
     *
     * @param userId        filter by user ID (optional)
     * @param associationId filter by association ID (optional)
     * @param roleId        filter by role ID (optional)
     * @param pageable      pagination and sorting information
     * @return a page of matching role assignments
     */
    default Page<UserAssociationRoleEntity> findAllByFilters(
            Long userId, Long associationId, Long roleId,
            @NonNull Pageable pageable) {

        QUserAssociationRoleEntity uar = QUserAssociationRoleEntity.userAssociationRoleEntity;
        BooleanBuilder builder = new BooleanBuilder();

        // Filter by user
        if (userId != null) {
            builder.and(uar.user.id.eq(userId));
        }

        // Filter by association
        if (associationId != null) {
            builder.and(uar.association.id.eq(associationId));
        }

        // Filter by role
        if (roleId != null) {
            builder.and(uar.role.id.eq(roleId));
        }

        return this.findAll(builder, pageable);
    }
}