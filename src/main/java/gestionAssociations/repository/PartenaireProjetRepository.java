package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.entity.PartenaireProjetEntity;
import gestionAssociations.entity.QPartenaireProjetEntity;
import gestionAssociations.enums.TypePartenaire;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import lombok.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartenaireProjetRepository extends JpaRepository<PartenaireProjetEntity, Long>,
        QuerydslPredicateExecutor<PartenaireProjetEntity> {

    /**
     * Returns all partners for a given project.
     *
     * @param projetId the ID of the project
     * @return list of partners
     */
    List<PartenaireProjetEntity> findByProjetId(Long projetId);

    /**
     * Returns all partners of a given type for a given project.
     *
     * @param projetId the ID of the project
     * @param type     the partner type
     * @return list of matching partners
     */
    List<PartenaireProjetEntity> findByProjetIdAndType(Long projetId, TypePartenaire type);

    /**
     * Returns a paginated list of partners matching the given filter criteria.
     * All filter fields are optional — only non-null values are applied.
     *
     * @param projetId the ID of the project to filter by (optional)
     * @param type     the partner type to filter by (optional)
     * @param pageable pagination and sorting information
     * @return a page of matching partners
     */
    default Page<PartenaireProjetEntity> findAllByFilters(Long projetId, TypePartenaire type,
                                                          @NonNull Pageable pageable) {

        QPartenaireProjetEntity partenaire = QPartenaireProjetEntity.partenaireProjetEntity;
        BooleanBuilder builder = new BooleanBuilder();

        // Filter by project
        if (projetId != null) {
            builder.and(partenaire.projet.id.eq(projetId));
        }

        // Filter by partner type
        if (type != null) {
            builder.and(partenaire.type.eq(type));
        }

        return this.findAll(builder, pageable);
    }
}