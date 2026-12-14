package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.EmailEnvoyeFilter;
import gestionAssociations.entity.EmailEnvoyeEntity;
import gestionAssociations.entity.QEmailEnvoyeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailEnvoyeRepository
        extends JpaRepository<EmailEnvoyeEntity, Long>,
        QuerydslPredicateExecutor<EmailEnvoyeEntity> {

    List<EmailEnvoyeEntity> findByDestinataire(
            String destinataire
    );

    List<EmailEnvoyeEntity> findByAssociationId(
            Long associationId
    );

    List<EmailEnvoyeEntity> findByAssociationIdAndDestinataire(
            Long associationId,
            String destinataire
    );

    default Page<EmailEnvoyeEntity> findAllByFilters(
            @NonNull EmailEnvoyeFilter filter,
            @NonNull Pageable pageable) {

        QEmailEnvoyeEntity email =
                QEmailEnvoyeEntity.emailEnvoyeEntity;

        BooleanBuilder builder = new BooleanBuilder();

        if (filter.getNomExpediteur() != null
                && !filter.getNomExpediteur().isBlank()) {

            builder.and(
                    email.nomExpediteur.containsIgnoreCase(
                            filter.getNomExpediteur()
                    )
            );
        }

        if (filter.getDestinataire() != null
                && !filter.getDestinataire().isBlank()) {

            builder.and(
                    email.destinataire.containsIgnoreCase(
                            filter.getDestinataire()
                    )
            );
        }

        if (filter.getSujet() != null
                && !filter.getSujet().isBlank()) {

            builder.and(
                    email.sujet.containsIgnoreCase(
                            filter.getSujet()
                    )
            );
        }

        if (filter.getDateEnvoiFrom() != null) {

            builder.and(
                    email.dateEnvoi.goe(
                            filter.getDateEnvoiFrom()
                    )
            );
        }

        if (filter.getDateEnvoiTo() != null) {

            builder.and(
                    email.dateEnvoi.loe(
                            filter.getDateEnvoiTo()
                    )
            );
        }

        if (filter.getAssociationId() != null) {

            builder.and(
                    email.association.id.eq(
                            filter.getAssociationId()
                    )
            );
        }

        // Restrict results to authorized associations.
        if (filter.getAssociationIds() != null) {

            if (filter.getAssociationIds().isEmpty()) {
                return Page.empty(pageable);
            }

            builder.and(
                    email.association.id.in(
                            filter.getAssociationIds()
                    )
            );
        }

        if (filter.getStatutEnvoi() != null
                && !filter.getStatutEnvoi().isBlank()) {

            builder.and(
                    email.statutEnvoi.equalsIgnoreCase(
                            filter.getStatutEnvoi()
                    )
            );
        }

        return findAll(builder, pageable);
    }
}