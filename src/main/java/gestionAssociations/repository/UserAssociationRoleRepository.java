package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.entity.QUserAssociationRole;
import gestionAssociations.entity.UserAssociationRole;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserAssociationRoleRepository extends CrudRepository<UserAssociationRole, Long>, QuerydslPredicateExecutor<UserAssociationRole> {

    List<UserAssociationRole> findByUserId(Long userId);

    List<UserAssociationRole> findByAssociationId(Long associationId);

    Optional<UserAssociationRole> findByUserIdAndAssociationId(Long userId, Long associationId);

    boolean existsByUserIdAndAssociationId(Long userId, Long associationId);

    default Page<UserAssociationRole> findAllByFilters(Long userId, Long associationId, Long roleId, @NonNull Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();

        if (userId != null) {
            builder.and(QUserAssociationRole.userAssociationRole.user.id.eq(userId));
        }

        if (associationId != null) {
            builder.and(QUserAssociationRole.userAssociationRole.association.id.eq(associationId));
        }

        if (roleId != null) {
            builder.and(QUserAssociationRole.userAssociationRole.role.id.eq(roleId));
        }

        return this.findAll(builder, pageable);
    }
}