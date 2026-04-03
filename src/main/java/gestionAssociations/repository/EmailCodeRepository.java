package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.entity.EmailCodeEntity;
import gestionAssociations.entity.QEmailCodeEntity;
import io.micrometer.common.lang.NonNull;
import io.micrometer.common.util.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface EmailCodeRepository extends JpaRepository<EmailCodeEntity, Long>, QuerydslPredicateExecutor<EmailCodeEntity> {

    Optional<EmailCodeEntity> findByEmail(String email);

    Optional<EmailCodeEntity> findByEmailAndDateExpirationAfter(String email, LocalDateTime now);

    void deleteByDateExpirationBefore(LocalDateTime now);

    default Page<EmailCodeEntity> findAllByFilters(String email, @NonNull Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();

        if (StringUtils.isNotEmpty(email)) {
            builder.and(QEmailCodeEntity.emailCodeEntity.email.containsIgnoreCase(email));
        }

        return this.findAll(builder, pageable);
    }
}