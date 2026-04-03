package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.entity.CotisationConfigEntity;
import gestionAssociations.entity.QCotisationConfigEntity;
import io.micrometer.common.lang.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface CotisationConfigRepository extends JpaRepository<CotisationConfigEntity, Long>, QuerydslPredicateExecutor<CotisationConfigEntity> {


    Optional<CotisationConfigEntity> findByAssociationId(Long associationId);

    boolean existsByAssociationId(Long associationId);

    void deleteByAssociationId(Long associationId);

    default Page<CotisationConfigEntity> findAllByFilters(CotisationConfigEntity.Periodicite periodicite, Integer jourLimitePaiement, @NonNull Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();

        if (periodicite != null) {
            builder.and(QCotisationConfigEntity.cotisationConfigEntity.periodicite.eq(periodicite));
        }

        if (jourLimitePaiement != null) {
            builder.and(QCotisationConfigEntity.cotisationConfigEntity.jourLimitePaiement.eq(jourLimitePaiement));
        }

        return this.findAll(builder, pageable);
    }
}
