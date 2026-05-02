package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.UserFilter;
import gestionAssociations.entity.QUserEntity;
import gestionAssociations.entity.UserEntity;
import io.micrometer.common.lang.NonNull;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long>,
        QuerydslPredicateExecutor<UserEntity> {

    Optional<UserEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    // ✅ FIX : DISTINCT + QueryHint pour éviter les doublons qui corrompent le password
    @Query("SELECT DISTINCT u FROM UserEntity u LEFT JOIN FETCH u.userAssociationRoles uar LEFT JOIN FETCH uar.association LEFT JOIN FETCH uar.role WHERE u.email = :email")
    @QueryHints(@QueryHint(name = "hibernate.query.passDistinctThrough", value = "false"))
    Optional<UserEntity> findByEmailWithRoles(@Param("email") String email);

    default Page<UserEntity> findAllByFilters(UserFilter filter, @NonNull Pageable pageable) {

        QUserEntity user = QUserEntity.userEntity;
        BooleanBuilder builder = new BooleanBuilder();

        if (filter == null) {
            return this.findAll(builder, pageable);
        }

        if (filter.getActive() != null) {
            builder.and(user.active.eq(filter.getActive()));
        }

        if (filter.getAssociationId() != null) {
            builder.and(user.userAssociationRoles.any().association.id.eq(filter.getAssociationId()));
        }

        if (filter.getRoleName() != null && !filter.getRoleName().isBlank()) {
            builder.and(
                    user.userAssociationRoles.any().role.name
                            .equalsIgnoreCase(filter.getRoleName())
            );
        }

        return this.findAll(builder, pageable);
    }
}