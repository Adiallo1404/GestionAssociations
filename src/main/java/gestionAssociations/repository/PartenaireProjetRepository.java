package gestionAssociations.repository;

import gestionAssociations.entity.PartenaireProjetEntity;
import gestionAssociations.entity.QPartenaireProjetEntity;
import com.querydsl.core.BooleanBuilder;
import gestionAssociations.enums.TypePartenaire;
import io.micrometer.common.lang.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartenaireProjetRepository extends JpaRepository<PartenaireProjetEntity, Long>, QuerydslPredicateExecutor<PartenaireProjetEntity> {

    List<PartenaireProjetEntity> findByProjetId(Long projetId);
    List<PartenaireProjetEntity> findByProjetIdAndType(Long projetId, TypePartenaire type);

    default Page<PartenaireProjetEntity> findAllByFilters(Long projetId, TypePartenaire type, @NonNull Pageable pageable) {

        BooleanBuilder builder = new BooleanBuilder();

        if (projetId != null) {
            builder.and(QPartenaireProjetEntity.partenaireProjetEntity.projet.id.eq(projetId));
        }

        if (type != null) {
            builder.and(QPartenaireProjetEntity.partenaireProjetEntity.type.eq(type));
        }

        return this.findAll(builder, pageable);
    }
}