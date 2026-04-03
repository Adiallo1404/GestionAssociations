package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import org.springframework.data.domain.Pageable;
import gestionAssociations.dto.filter.AssociationFilter;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.QAssociationEntity;
import io.micrometer.common.lang.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository

public interface AssociationRepository extends JpaRepository<AssociationEntity, Long>, QuerydslPredicateExecutor<AssociationEntity> {


    Optional<AssociationEntity> findByName(String name);
    List<AssociationEntity> findByCity(String city);
    List<AssociationEntity> findByNameContainingIgnoreCase(String name);
    boolean existsByName(String name);
    List<AssociationEntity> findByDateCreationAfter(LocalDateTime date);

    default Page<AssociationEntity> findAllByFilters(AssociationFilter filter, @NonNull Pageable pageable) {

        BooleanBuilder builder = new BooleanBuilder();

        if (filter.getName() != null && !filter.getName().isBlank()) {
            builder.and(QAssociationEntity.associationEntity.name.containsIgnoreCase(filter.getName().toLowerCase()));
        }

        if (filter.getCity() != null && !filter.getCity().isBlank()) {
            builder.and(QAssociationEntity.associationEntity.city.containsIgnoreCase(filter.getCity().toLowerCase()));
        }

        if (filter.getDateCreation() != null) {
            builder.and(QAssociationEntity.associationEntity.dateCreation.eq(filter.getDateCreation()));
        }

        return this.findAll(builder, pageable);
    }

}

