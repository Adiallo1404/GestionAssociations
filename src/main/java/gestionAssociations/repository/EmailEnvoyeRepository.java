package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.EmailEnvoyeFilter;
import gestionAssociations.entity.EmailEnvoyeEntity;
import gestionAssociations.entity.QEmailEnvoyeEntity;
import io.micrometer.common.lang.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailEnvoyeRepository extends JpaRepository<EmailEnvoyeEntity, Long>,QuerydslPredicateExecutor<EmailEnvoyeEntity> {

    List<EmailEnvoyeEntity> findByDestinataire(String destinataire);

    List<EmailEnvoyeEntity> findByAssociationId(Long associationId);

    List<EmailEnvoyeEntity> findByAssociationIdAndDestinataire(Long associationId, String destinataire);

    default Page<EmailEnvoyeEntity> findAllByFilters(EmailEnvoyeFilter filter, @NonNull Pageable pageable) {

        BooleanBuilder builder = new BooleanBuilder();

        if (filter.getNomExpediteur() != null && !filter.getNomExpediteur().isBlank()) {
            builder.and(QEmailEnvoyeEntity.emailEnvoyeEntity.nomExpediteur.containsIgnoreCase(filter.getNomExpediteur().toLowerCase()));
        }

        if (filter.getDestinataire() != null && !filter.getDestinataire().isBlank()) {
            builder.and(QEmailEnvoyeEntity.emailEnvoyeEntity.destinataire.containsIgnoreCase(filter.getDestinataire().toLowerCase()));
        }

        if (filter.getSujet() != null && !filter.getSujet().isBlank()) {
            builder.and(QEmailEnvoyeEntity.emailEnvoyeEntity.sujet.containsIgnoreCase(filter.getSujet().toLowerCase()));
        }

        if (filter.getDateEnvoi() != null) {
            builder.and(QEmailEnvoyeEntity.emailEnvoyeEntity.dateEnvoi.eq(filter.getDateEnvoi()));
        }

        if (filter.getAssociationId() != null) {
            builder.and(QEmailEnvoyeEntity.emailEnvoyeEntity.association.id.eq(filter.getAssociationId()));
        }

        if (filter.getStatutEnvoi() != null && !filter.getStatutEnvoi().isBlank()) {
            builder.and(QEmailEnvoyeEntity.emailEnvoyeEntity.statutEnvoi.equalsIgnoreCase(filter.getStatutEnvoi()));
        }

        return this.findAll(builder, pageable);
    }
}