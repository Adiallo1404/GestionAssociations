package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.entity.EmailCodeEntity;
import gestionAssociations.entity.QEmailCodeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface EmailCodeRepository extends JpaRepository<EmailCodeEntity, Long>,
        QuerydslPredicateExecutor<EmailCodeEntity> {

    /**
     * Returns the email code associated with the given address.
     *
     * @param email the email address
     * @return the matching email code if found
     */
    Optional<EmailCodeEntity> findByEmail(String email);

    /**
     * Returns a valid email code for the given address if it has not yet expired.
     *
     * @param email the email address
     * @param now   the current date-time used as the expiration threshold
     * @return the matching code if still valid
     */
    Optional<EmailCodeEntity> findByEmailAndDateExpirationAfter(String email, LocalDateTime now);

    /**
     * Deletes all expired email codes whose expiration date is before the given date-time.
     * Used for scheduled cleanup of stale verification codes.
     *
     * @param now the current date-time used as the expiration threshold
     */
    void deleteByDateExpirationBefore(LocalDateTime now);

    /**
     * Returns a paginated list of email codes matching the given email filter.
     * The filter is optional — if null or blank, all codes are returned.
     *
     * @param email    optional email filter (case-insensitive partial match)
     * @param pageable pagination and sorting information
     * @return a page of matching email codes
     */
    default Page<EmailCodeEntity> findAllByFilters(String email, @NonNull Pageable pageable) {

        QEmailCodeEntity emailCode = QEmailCodeEntity.emailCodeEntity;
        BooleanBuilder builder = new BooleanBuilder();

        // Filter by email (case-insensitive partial match)
        if (StringUtils.hasText(email)) {
            builder.and(emailCode.email.containsIgnoreCase(email));
        }

        return this.findAll(builder, pageable);
    }
}