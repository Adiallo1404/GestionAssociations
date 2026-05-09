package gestionAssociations.services;

import gestionAssociations.dto.EmailEnvoyeDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmailEnvoyeService {

    // 🔵 Envoi depuis le back-office (avec association)
    EmailEnvoyeDto sendEmail(@Valid EmailEnvoyeDto emailEnvoyeDto);

    // 🟢 Envoi depuis le formulaire de contact public (sans association)
    EmailEnvoyeDto sendContactEmail(@Valid EmailEnvoyeDto emailEnvoyeDto);

    EmailEnvoyeDto getEmailById(Long id);

    EmailEnvoyeDto deleteEmail(Long id);

    Page<EmailEnvoyeDto> getEmailsByFilters(String nomExpediteur, String destinataire, String sujet, String statutEnvoi, Long associationId, Pageable pageable
    );
}