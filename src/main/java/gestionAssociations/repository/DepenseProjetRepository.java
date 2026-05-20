package gestionAssociations.repository;

import gestionAssociations.entity.DepenseProjetEntity;
import gestionAssociations.entity.QDepenseProjetEntity;
import com.querydsl.core.BooleanBuilder;
import io.micrometer.common.lang.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface DepenseProjetRepository extends JpaRepository<DepenseProjetEntity, Long>, QuerydslPredicateExecutor<DepenseProjetEntity> {

    List<DepenseProjetEntity> findByProjetId(Long projetId);

    @Query("SELECT COALESCE(SUM(d.montant), 0) FROM DepenseProjetEntity d WHERE d.projet.id = :projetId")
    BigDecimal sumMontantByProjetId(Long projetId);

    default Page<DepenseProjetEntity> findAllByFilters(Long projetId, @NonNull Pageable pageable) {

        BooleanBuilder builder = new BooleanBuilder();

        if (projetId != null) {
            builder.and(QDepenseProjetEntity.depenseProjetEntity.projet.id.eq(projetId));
        }

        return this.findAll(builder, pageable);
    }
}