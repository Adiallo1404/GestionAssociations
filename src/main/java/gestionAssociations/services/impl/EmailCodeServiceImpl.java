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
import java.util.Random;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailCodeServiceImpl implements EmailCodeService {


    static final String EMAIL_CODE                  = "EmailCode";
    static final int    CODE_LENGTH                 = 6;

    final EmailCodeRepository emailCodeRepository;
    final UserRepository userRepository;
    final EmailCodeMapper emailCodeMapper;

    @Override
    public EmailCodeDto generateCode(String email) {

        /* Suppression de l'ancien code si existant pour cet email */
        emailCodeRepository.findByEmail(email)
                .ifPresent(existing -> emailCodeRepository.delete(existing));

        /* Génération d'un code numérique aléatoire */
        String code = generateRandomCode();

        /* Construction de l'entité */
        EmailCodeEntity entity = EmailCodeEntity.builder()
                .email(email)
                .code(code)
                .build();

        /* Rattachement optionnel de l'utilisateur si son email est connu en base */
        userRepository.findByEmail(email)
                .ifPresent(entity::setUser);

        EmailCodeEntity saved = emailCodeRepository.save(entity);

        log.info("generateCode end ok - email: {}, expiration: {}", email, saved.getDateExpiration());

        return emailCodeMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmailCodeDto verifyCode(String email, String code) {

        /* Récupération du code non expiré pour cet email */
        EmailCodeEntity entity = emailCodeRepository.findByEmailAndDateExpirationAfter(email, LocalDateTime.now())
                .orElseThrow(() -> new ResourceNotFoundException(EMAIL_CODE, email));

        /* Vérification de la correspondance du code */
        if (!entity.getCode().equals(code)) {
            throw new ResourceNotFoundException(EMAIL_CODE, email);
        }

        log.info("verifyCode end ok - email: {}", email);

        return emailCodeMapper.toDto(entity);
    }

    @Override
    public EmailCodeDto deleteExpiredCodes() {

        /* Récupération du nombre de codes expirés avant suppression pour le log */
        long countBefore = emailCodeRepository.count();

        /* Suppression de tous les codes dont la date d'expiration est dépassée */
        emailCodeRepository.deleteByDateExpirationBefore(LocalDateTime.now());

        long countAfter = emailCodeRepository.count();

        log.info("deleteExpiredCodes end ok - supprimés: {}", countBefore - countAfter);

        /* Retour d'un Dto vide — aucun code spécifique n'est retourné pour une suppression en masse */
        return EmailCodeDto.builder().build();
    }

    private String generateRandomCode() {
        java.security.SecureRandom random = new java.security.SecureRandom();
        int code = random.nextInt((int) Math.pow(10, CODE_LENGTH));
        return String.format("%0" + CODE_LENGTH + "d", code);
    }
}
