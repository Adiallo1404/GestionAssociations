package gestionAssociations.repository;

import gestionAssociations.entity.RoleEntity;
import gestionAssociations.entity.QRoleEntity;
import com.querydsl.core.BooleanBuilder;
import gestionAssociations.enums.Permission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends CrudRepository<RoleEntity, Long>, QuerydslPredicateExecutor<RoleEntity> {


    boolean existsByName(String name);

    Optional<RoleEntity> findByName(String name);


    default Page<RoleEntity> findAllByFilters(String name, Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();

        if (name != null && !name.isBlank()) {
            builder.and(QRoleEntity.roleEntity.name.containsIgnoreCase(name));
        }

        return findAll(builder, pageable);
    }

    List<RoleEntity> findByPermissionsContains(Permission permission);
}