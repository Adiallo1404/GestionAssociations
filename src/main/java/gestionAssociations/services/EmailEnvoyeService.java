package gestionAssociations.services;

import gestionAssociations.dto.EmailEnvoyeDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmailEnvoyeService {

    EmailEnvoyeDto sendEmail(@Valid EmailEnvoyeDto emailEnvoyeDto);

    EmailEnvoyeDto getEmailById(Long id);

    EmailEnvoyeDto deleteEmail(Long id);

    Page<EmailEnvoyeDto> getEmailsByFilters(String destinataire, String sujet, Long associationId, Pageable pageable);
}