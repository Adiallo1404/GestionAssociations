package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.entity.QRoleEntity;
import gestionAssociations.entity.RoleEntity;
import gestionAssociations.enums.Permission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, Long>,
        QuerydslPredicateExecutor<RoleEntity> {

    boolean existsByName(String name);

    Optional<RoleEntity> findByName(String name);

    /**
     * Returns all roles that include the given permission.
     *
     * @param permission the permission to filter by
     * @return list of matching roles
     */
    List<RoleEntity> findByPermissionsContains(Permission permission);

    /**
     * Returns a paginated list of roles matching the given name filter.
     *
     * @param name     the name to filter by (case-insensitive partial match, optional)
     * @param pageable pagination and sorting information
     * @return a page of matching roles
     */
    default Page<RoleEntity> findAllByFilters(String name, @NonNull Pageable pageable) {

        QRoleEntity role = QRoleEntity.roleEntity;
        BooleanBuilder builder = new BooleanBuilder();

        // Filter by name (case-insensitive partial match)
        if (name != null && !name.isBlank()) {
            builder.and(role.name.containsIgnoreCase(name));
        }

        return this.findAll(builder, pageable);
    }
}