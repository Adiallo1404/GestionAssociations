package gestionAssociations.services.impl;

import gestionAssociations.dto.EmailCodeDto;
import gestionAssociations.entity.EmailCodeEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.EmailCodeMapper;
import gestionAssociations.repository.EmailCodeRepository;
import gestionAssociations.repository.UserRepository;
import gestionAssociations.services.EmailCodeService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailCodeServiceImpl implements EmailCodeService {

    static final String EMAIL_CODE  = "EmailCode";
    static final int    CODE_LENGTH = 6;

    EmailCodeRepository   emailCodeRepository;
    UserRepository        userRepository;
    EmailCodeMapper       emailCodeMapper;
    BrevoEmailServiceImpl brevoEmailService; // envoi du code par email

    @Override
    public EmailCodeDto generateCode(String email) {

        // suppression de l'ancien code si existant
        emailCodeRepository.findByEmail(email)
                .ifPresent(emailCodeRepository::delete);

        // génération d'un code numérique aléatoire
        String code = generateRandomCode();

        // construction de l'entité
        EmailCodeEntity entity = EmailCodeEntity.builder()
                .email(email)
                .code(code)
                .build();

        // rattachement optionnel de l'utilisateur si son email est connu en base
        userRepository.findByEmail(email)
                .ifPresent(entity::setUser);

        EmailCodeEntity saved = emailCodeRepository.save(entity);

        // envoi du code par email via Brevo
        String sujet   = "GestAssoc — Votre code de vérification";
        String contenu = "Bonjour,\n\n"
                + "Votre code de vérification est : " + code + "\n\n"
                + "Ce code est valable 15 minutes.\n\n"
                + "Si vous n'avez pas fait cette demande, ignorez cet email.\n\n"
                + "— L'équipe GestAssoc";

        boolean ok = brevoEmailService.envoyerEmail(email, sujet, contenu);
        if (ok) {
            log.info("generateCode ok - email: {}, expiration: {}", email, saved.getDateExpiration());
        } else {
            log.error("generateCode - échec envoi email à {}", email);
        }

        return emailCodeMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmailCodeDto verifyCode(String email, String code) {

        // récupération du code non expiré pour cet email
        EmailCodeEntity entity = emailCodeRepository
                .findByEmailAndDateExpirationAfter(email, LocalDateTime.now())
                .orElseThrow(() -> new ResourceNotFoundException(EMAIL_CODE, email));

        // vérification de la correspondance du code
        if (!entity.getCode().equals(code)) {
            throw new ResourceNotFoundException(EMAIL_CODE, email);
        }

        log.info("verifyCode ok - email: {}", email);
        return emailCodeMapper.toDto(entity);
    }

    @Override
    public EmailCodeDto deleteExpiredCodes() {

        // suppression de tous les codes expirés
        long countBefore = emailCodeRepository.count();
        emailCodeRepository.deleteByDateExpirationBefore(LocalDateTime.now());
        long countAfter = emailCodeRepository.count();

        log.info("deleteExpiredCodes ok - supprimés: {}", countBefore - countAfter);

        // retour d'un Dto vide
        return EmailCodeDto.builder().build();
    }

    private String generateRandomCode() {
        java.security.SecureRandom random = new java.security.SecureRandom();
        int code = random.nextInt((int) Math.pow(10, CODE_LENGTH));
        return String.format("%0" + CODE_LENGTH + "d", code);
    }
}