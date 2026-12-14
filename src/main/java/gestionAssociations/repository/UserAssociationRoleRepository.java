package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.entity.QUserAssociationRoleEntity;
import gestionAssociations.entity.UserAssociationRoleEntity;
import gestionAssociations.enums.Permission;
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
    Optional<UserAssociationRoleEntity> findByUserIdAndAssociationId(
            Long userId,
            Long associationId
    );

    boolean existsByUserIdAndAssociationId(
            Long userId,
            Long associationId
    );

    /**
     * Checks whether a user has a specific role within an association.
     */
    boolean existsByUserIdAndAssociationIdAndRoleNameIgnoreCase(
            Long userId,
            Long associationId,
            String roleName
    );

    /**
     * Checks whether a user has a specific permission within an association.
     */
    @Query("""
            SELECT CASE WHEN COUNT(uar) > 0 THEN true ELSE false END
            FROM UserAssociationRoleEntity uar
            JOIN uar.role r
            JOIN r.permissions p
            WHERE uar.user.id = :userId
              AND uar.association.id = :associationId
              AND p = :permission
            """)
    boolean hasPermission(
            @Param("userId") Long userId,
            @Param("associationId") Long associationId,
            @Param("permission") Permission permission
    );

    /**
     * Returns all permissions assigned to a user within an association.
     */
    @Query("""
            SELECT DISTINCT p
            FROM UserAssociationRoleEntity uar
            JOIN uar.role r
            JOIN r.permissions p
            WHERE uar.user.id = :userId
              AND uar.association.id = :associationId
            """)
    Set<Permission> findPermissionsByUserIdAndAssociationId(
            @Param("userId") Long userId,
            @Param("associationId") Long associationId
    );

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
            Long userId,
            Long associationId,
            Long roleId,
            @NonNull Pageable pageable) {

        QUserAssociationRoleEntity uar =
                QUserAssociationRoleEntity.userAssociationRoleEntity;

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