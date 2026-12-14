package gestionAssociations.services;

import gestionAssociations.dto.EmailEnvoyeDto;
import gestionAssociations.dto.filter.EmailEnvoyeFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmailEnvoyeService {

    /**
     * Sends an email on behalf of an authorized association.
     */
    EmailEnvoyeDto sendEmail(EmailEnvoyeDto emailEnvoyeDto);

    /**
     * Sends an approved AI reminder using its execution
     * and recipient identifiers for idempotency.
     */
    EmailEnvoyeDto sendAiReminder(
            EmailEnvoyeDto emailEnvoyeDto,
            Long executionId,
            Long memberId
    );

    /**
     * Sends an email from the public contact form.
     */
    EmailEnvoyeDto sendContactEmail(
            EmailEnvoyeDto emailEnvoyeDto
    );

    /**
     * Retrieves a sent email by its ID.
     */
    EmailEnvoyeDto getEmailById(Long id);

    /**
     * Deletes a sent email by its ID.
     */
    void deleteEmail(Long id);

    /**
     * Returns paginated emails matching the given filters.
     */
    Page<EmailEnvoyeDto> getEmailsByFilters(
            EmailEnvoyeFilter filter,
            Pageable pageable
    );
}