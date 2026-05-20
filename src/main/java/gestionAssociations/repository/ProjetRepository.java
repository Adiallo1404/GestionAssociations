package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.ProjetFilter;
import gestionAssociations.entity.ProjetEntity;
import gestionAssociations.entity.QProjetEntity;
import gestionAssociations.enums.StatutProjet;
import io.micrometer.common.lang.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjetRepository extends JpaRepository<ProjetEntity, Long>, QuerydslPredicateExecutor<ProjetEntity> {

    List<ProjetEntity> findByAssociationId(Long associationId);
    List<ProjetEntity> findByStatut(StatutProjet statut);
    List<ProjetEntity> findByAssociationIdAndStatut(Long associationId, StatutProjet statut);
    List<ProjetEntity> findByChefDeProjetId(Long membreId);
    boolean existsByNomAndAssociationId(String nom, Long associationId);

    default Page<ProjetEntity> findAllByFilters(ProjetFilter filter, @NonNull Pageable pageable) {

        BooleanBuilder builder = new BooleanBuilder();

        if (filter.getNom() != null && !filter.getNom().isBlank()) {
            builder.and(QProjetEntity.projetEntity.nom.containsIgnoreCase(filter.getNom()));
        }

        if (filter.getStatut() != null) {
            builder.and(QProjetEntity.projetEntity.statut.eq(filter.getStatut()));
        }

        if (filter.getAssociationId() != null) {
            builder.and(QProjetEntity.projetEntity.association.id.eq(filter.getAssociationId()));
        }

        if (filter.getChefDeProjetId() != null) {
            builder.and(QProjetEntity.projetEntity.chefDeProjet.id.eq(filter.getChefDeProjetId()));
        }

        return this.findAll(builder, pageable);
    }
}