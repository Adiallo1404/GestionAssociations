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

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailCodeServiceImpl implements EmailCodeService {

    static final String      EMAIL_CODE   = "EmailCode";
    static final int         CODE_LENGTH  = 6;

    // Initialized once — SecureRandom is thread-safe and expensive to instantiate
    static final SecureRandom SECURE_RANDOM = new SecureRandom();

    EmailCodeRepository   emailCodeRepository;
    UserRepository        userRepository;
    EmailCodeMapper       emailCodeMapper;
    BrevoEmailServiceImpl brevoEmailService; // used to send the verification code by email

    @Override
    public EmailCodeDto generateCode(String email) {

        // Delete existing code if any
        emailCodeRepository.findByEmail(email)
                .ifPresent(emailCodeRepository::delete);

        // Generate a random numeric code
        String code = generateRandomCode();

        // Build the entity
        EmailCodeEntity entity = EmailCodeEntity.builder()
                .email(email)
                .code(code)
                .build();

        // Attach the user if their email is already registered
        userRepository.findByEmail(email)
                .ifPresent(entity::setUser);

        EmailCodeEntity saved = emailCodeRepository.save(entity);

        // Send the code by email via Brevo
        String subject = "GestAssoc — Your verification code";
        String content = "Hello,\n\n"
                + "Your verification code is: " + code + "\n\n"
                + "This code is valid for 15 minutes.\n\n"
                + "If you did not make this request, please ignore this email.\n\n"
                + "— The GestAssoc Team";

        boolean ok = brevoEmailService.envoyerEmail(email, subject, content);
        if (ok) {
            log.info("generateCode ok - email: {}, expiration: {}", email, saved.getDateExpiration());
        } else {
            log.error("generateCode - email delivery failed for: {}", email);
        }

        return emailCodeMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmailCodeDto verifyCode(String email, String code) {

        // Retrieve the non-expired code for this email
        EmailCodeEntity entity = emailCodeRepository
                .findByEmailAndDateExpirationAfter(email, LocalDateTime.now())
                .orElseThrow(() -> new ResourceNotFoundException(EMAIL_CODE, email));

        // Verify the code matches
        if (!entity.getCode().equals(code)) {
            throw new ResourceNotFoundException(EMAIL_CODE, email);
        }

        log.info("verifyCode ok - email: {}", email);
        return emailCodeMapper.toDto(entity);
    }

    @Override
    public void deleteExpiredCodes() {
        emailCodeRepository.deleteByDateExpirationBefore(LocalDateTime.now());
        log.info("deleteExpiredCodes ok");
    }

    private String generateRandomCode() {
        int code = SECURE_RANDOM.nextInt((int) Math.pow(10, CODE_LENGTH));
        return String.format("%0" + CODE_LENGTH + "d", code);
    }
}