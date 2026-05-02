package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.entity.QUserAssociationRoleEntity;
import gestionAssociations.entity.UserAssociationRoleEntity;
import gestionAssociations.entity.QUserAssociationRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserAssociationRoleRepository extends JpaRepository<UserAssociationRoleEntity, Long>, QuerydslPredicateExecutor<UserAssociationRoleEntity>{

    List<UserAssociationRoleEntity> findByUserId(Long userId);

    List<UserAssociationRoleEntity> findByAssociationId(Long associationId);

    Optional<UserAssociationRoleEntity> findByUserIdAndAssociationId(Long userId, Long associationId);

    boolean existsByUserIdAndAssociationId(Long userId, Long associationId);

    default Page<UserAssociationRoleEntity> findAllByFilters(Long userId, Long associationId, Long roleId, @NonNull Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();

        if (userId != null) {
            builder.and(QUserAssociationRoleEntity.userAssociationRoleEntity.user.id.eq(userId));
        }

        if (associationId != null) {
            builder.and(QUserAssociationRoleEntity.userAssociationRoleEntity.association.id.eq(associationId));
        }

        if (roleId != null) {
            builder.and(QUserAssociationRoleEntity.userAssociationRoleEntity.role.id.eq(roleId));
        }

        return this.findAll(builder, pageable);
    }
}