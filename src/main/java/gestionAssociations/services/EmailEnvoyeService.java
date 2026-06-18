package gestionAssociations.services;

import gestionAssociations.dto.EmailEnvoyeDto;
import gestionAssociations.dto.filter.EmailEnvoyeFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmailEnvoyeService {

    /**
     * Sends an email from the back-office on behalf of an association.
     * Throws an exception if the association is not found.
     *
     * @param emailEnvoyeDto the email data to send
     * @return the saved sent email
     */
    EmailEnvoyeDto sendEmail(EmailEnvoyeDto emailEnvoyeDto);

    /**
     * Sends an email from the public contact form.
     * No association is required for this operation.
     *
     * @param emailEnvoyeDto the email data to send
     * @return the saved sent email
     */
    EmailEnvoyeDto sendContactEmail(EmailEnvoyeDto emailEnvoyeDto);

    /**
     * Retrieves a sent email by its ID.
     * Throws an exception if no email is found for the given ID.
     *
     * @param id the ID of the sent email
     * @return the sent email found
     */
    EmailEnvoyeDto getEmailById(Long id);

    /**
     * Deletes a sent email by its ID.
     * Throws an exception if no email is found for the given ID.
     *
     * @param id the ID of the sent email to delete
     */
    void deleteEmail(Long id);

    /**
     * Returns a paginated list of sent emails matching the given filter criteria.
     *
     * @param filter   the filter criteria
     * @param pageable pagination and sorting information
     * @return a page of matching sent emails
     */
    Page<EmailEnvoyeDto> getEmailsByFilters(EmailEnvoyeFilter filter, Pageable pageable);
}