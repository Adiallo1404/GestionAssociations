package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.UserFilter;
import gestionAssociations.entity.QUserEntity;
import gestionAssociations.entity.UserEntity;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long>,
        QuerydslPredicateExecutor<UserEntity> {

    Optional<UserEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    /**
     * Loads a user with all their association roles eagerly fetched.
     * Uses DISTINCT and passDistinctThrough=false to prevent duplicate results
     * caused by JOIN FETCH on collections, without adding DISTINCT to the SQL query.
     * Used during authentication to load the full security context in a single query.
     *
     * @param email the user's email
     * @return the user with roles, or empty if not found
     */
    @Query("""
        SELECT DISTINCT u FROM UserEntity u
        LEFT JOIN FETCH u.userAssociationRoles uar
        LEFT JOIN FETCH uar.association
        LEFT JOIN FETCH uar.role
        WHERE u.email = :email
    """)
    @QueryHints(@QueryHint(name = "hibernate.query.passDistinctThrough", value = "false"))
    Optional<UserEntity> findByEmailWithRoles(@Param("email") String email);

    /**
     * Returns a paginated list of users matching the given filter criteria.
     * All filter fields are optional — only non-null values are applied.
     *
     * @param filter   the filter criteria
     * @param pageable pagination and sorting information
     * @return a page of matching users
     */
    default Page<UserEntity> findAllByFilters(UserFilter filter, @NonNull Pageable pageable) {

        QUserEntity user = QUserEntity.userEntity;
        BooleanBuilder builder = new BooleanBuilder();

        if (filter == null) {
            return this.findAll(builder, pageable);
        }

        // Filter by email (case-insensitive partial match)
        if (filter.getEmail() != null && !filter.getEmail().isBlank()) {
            builder.and(user.email.containsIgnoreCase(filter.getEmail()));
        }

        // Filter by first name (case-insensitive partial match)
        if (filter.getFirstName() != null && !filter.getFirstName().isBlank()) {
            builder.and(user.firstName.containsIgnoreCase(filter.getFirstName()));
        }

        // Filter by last name (case-insensitive partial match)
        if (filter.getLastName() != null && !filter.getLastName().isBlank()) {
            builder.and(user.lastName.containsIgnoreCase(filter.getLastName()));
        }

        // Filter by active status
        if (filter.getActive() != null) {
            builder.and(user.active.eq(filter.getActive()));
        }

        // Filter by creation date range
        if (filter.getDateCreationFrom() != null) {
            builder.and(user.dateCreation.goe(filter.getDateCreationFrom()));
        }

        if (filter.getDateCreationTo() != null) {
            builder.and(user.dateCreation.loe(filter.getDateCreationTo()));
        }

        // Filter by association
        if (filter.getAssociationId() != null) {
            builder.and(user.userAssociationRoles.any().association.id.eq(filter.getAssociationId()));
        }

        // Filter by global role
        if (filter.getGlobalRole() != null) {
            builder.and(user.globalRole.eq(filter.getGlobalRole()));
        }

        return this.findAll(builder, pageable);
    }
}