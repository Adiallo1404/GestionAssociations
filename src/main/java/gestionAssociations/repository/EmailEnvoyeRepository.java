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
public interface EmailEnvoyeRepository extends JpaRepository<EmailEnvoyeEntity, Long>,
        QuerydslPredicateExecutor<EmailEnvoyeEntity> {

    /**
     * Returns all sent emails for a given recipient.
     *
     * @param destinataire the recipient email address
     * @return list of sent emails
     */
    List<EmailEnvoyeEntity> findByDestinataire(String destinataire);

    /**
     * Returns all sent emails for a given association.
     *
     * @param associationId the ID of the association
     * @return list of sent emails
     */
    List<EmailEnvoyeEntity> findByAssociationId(Long associationId);

    /**
     * Returns all sent emails for a given association and recipient.
     *
     * @param associationId the ID of the association
     * @param destinataire  the recipient email address
     * @return list of sent emails
     */
    List<EmailEnvoyeEntity> findByAssociationIdAndDestinataire(Long associationId, String destinataire);

    /**
     * Returns a paginated list of sent emails matching the given filter criteria.
     * All filter fields are optional — only non-null/non-blank values are applied.
     *
     * @param filter   the filter criteria (must not be null)
     * @param pageable pagination and sorting information
     * @return a page of matching sent emails
     */
    default Page<EmailEnvoyeEntity> findAllByFilters(@NonNull EmailEnvoyeFilter filter,
                                                     @NonNull Pageable pageable) {

        QEmailEnvoyeEntity email = QEmailEnvoyeEntity.emailEnvoyeEntity;
        BooleanBuilder builder = new BooleanBuilder();

        // Filter by sender name (case-insensitive partial match)
        if (filter.getNomExpediteur() != null && !filter.getNomExpediteur().isBlank())
            builder.and(email.nomExpediteur.containsIgnoreCase(filter.getNomExpediteur()));

        // Filter by recipient (case-insensitive partial match)
        if (filter.getDestinataire() != null && !filter.getDestinataire().isBlank())
            builder.and(email.destinataire.containsIgnoreCase(filter.getDestinataire()));

        // Filter by subject (case-insensitive partial match)
        if (filter.getSujet() != null && !filter.getSujet().isBlank())
            builder.and(email.sujet.containsIgnoreCase(filter.getSujet()));

        // Filter by send date range
        if (filter.getDateEnvoiFrom() != null)
            builder.and(email.dateEnvoi.goe(filter.getDateEnvoiFrom()));

        if (filter.getDateEnvoiTo() != null)
            builder.and(email.dateEnvoi.loe(filter.getDateEnvoiTo()));

        // Filter by association
        if (filter.getAssociationId() != null)
            builder.and(email.association.id.eq(filter.getAssociationId()));

        // Filter by send status (case-insensitive exact match)
        if (filter.getStatutEnvoi() != null && !filter.getStatutEnvoi().isBlank())
            builder.and(email.statutEnvoi.equalsIgnoreCase(filter.getStatutEnvoi()));

        return this.findAll(builder, pageable);
    }
}