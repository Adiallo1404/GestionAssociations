package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.UserFilter;
import gestionAssociations.entity.QUserAssociationRole;
import gestionAssociations.entity.QUserEntity;
import gestionAssociations.entity.UserEntity;
import io.micrometer.common.lang.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;
import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long>, QuerydslPredicateExecutor<UserEntity> {

    Optional<UserEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    default Page<UserEntity> findAllByFilters(UserFilter filter, @NonNull Pageable pageable) {

        QUserEntity user = QUserEntity.userEntity;
        QUserAssociationRole userRole = QUserAssociationRole.userAssociationRole;

        BooleanBuilder builder = new BooleanBuilder();

        if (filter.getEmail() != null && !filter.getEmail().isBlank()) {
            builder.and(user.email.containsIgnoreCase(filter.getEmail()));
        }

        if (filter.getFirstName() != null && !filter.getFirstName().isBlank()) {
            builder.and(user.firstName.containsIgnoreCase(filter.getFirstName()));
        }

        if (filter.getLastName() != null && !filter.getLastName().isBlank()) {
            builder.and(user.lastName.containsIgnoreCase(filter.getLastName()));
        }

        if (filter.getActive() != null) {
            builder.and(user.active.eq(filter.getActive()));
        }

        if (filter.getGlobalRole() != null && !filter.getGlobalRole().isBlank()) {
            builder.and(user.globalRole.eq(filter.getGlobalRole()));
        }

        // Filtrage par association via les UserAssociationRoles
        if (filter.getAssociationId() != null) {
            builder.and(user.userAssociationRoles.any().association.id.eq(filter.getAssociationId()));
        }

        // Filtrage par rôle dans l'association
        if (filter.getRoleName() != null && !filter.getRoleName().isBlank()) {
            builder.and(user.userAssociationRoles.any().role.name.eq(filter.getRoleName()));
        }

        return this.findAll(builder, pageable);
    }
}