package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.ProjetFilter;
import gestionAssociations.entity.ProjetEntity;
import gestionAssociations.entity.QProjetEntity;
import gestionAssociations.enums.StatutProjet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjetRepository extends JpaRepository<ProjetEntity, Long>,
        QuerydslPredicateExecutor<ProjetEntity> {

    List<ProjetEntity> findByAssociationId(Long associationId);
    List<ProjetEntity> findByStatut(StatutProjet statut);
    List<ProjetEntity> findByAssociationIdAndStatut(Long associationId, StatutProjet statut);
    List<ProjetEntity> findByChefDeProjetId(Long membreId);

    /**
     * Checks whether a project with the same name already exists in the given association.
     * Used during creation to prevent duplicate project names within the same association.
     *
     * @param nom           the project name
     * @param associationId the ID of the association
     * @return true if a project with this name already exists, false otherwise
     */
    boolean existsByNomAndAssociationId(String nom, Long associationId);

    /**
     * Returns a paginated list of projects matching the given filter criteria.
     * All filter fields are optional — only non-null values are applied.
     *
     * @param filter   the filter criteria (must not be null)
     * @param pageable pagination and sorting information
     * @return a page of matching projects
     */
    default Page<ProjetEntity> findAllByFilters(@NonNull ProjetFilter filter,
                                                @NonNull Pageable pageable) {

        QProjetEntity projet = QProjetEntity.projetEntity;
        BooleanBuilder builder = new BooleanBuilder();

        // Filter by name (case-insensitive partial match)
        if (filter.getNom() != null && !filter.getNom().isBlank()) {
            builder.and(projet.nom.containsIgnoreCase(filter.getNom()));
        }

        // Filter by status
        if (filter.getStatut() != null) {
            builder.and(projet.statut.eq(filter.getStatut()));
        }

        // Filter by single association
        if (filter.getAssociationId() != null) {
            builder.and(projet.association.id.eq(filter.getAssociationId()));
        }

        // Filter by multiple associations — used when admin belongs to several associations
        if (filter.getAssociationIds() != null && !filter.getAssociationIds().isEmpty()) {
            builder.and(projet.association.id.in(filter.getAssociationIds()));
        }

        // Filter by project manager
        if (filter.getChefDeProjetId() != null) {
            builder.and(projet.chefDeProjet.id.eq(filter.getChefDeProjetId()));
        }

        return this.findAll(builder, pageable);
    }
}