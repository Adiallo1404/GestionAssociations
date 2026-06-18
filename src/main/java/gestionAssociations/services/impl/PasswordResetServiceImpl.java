package gestionAssociations.services.impl;

import gestionAssociations.entity.PasswordResetTokenEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.repository.PasswordResetTokenRepository;
import gestionAssociations.repository.UserRepository;
import gestionAssociations.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl {

    private final PasswordResetTokenRepository tokenRepo;
    private final UserRepository               userRepo;
    private final UserService                  userService;
    private final BrevoEmailServiceImpl        brevoEmailService;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    public void sendResetEmail(String email) {
        userRepo.findByEmail(email).ifPresent(user -> {

            // Invalidate any existing reset token for this email before creating a new one
            tokenRepo.deleteByEmail(email);

            String token = UUID.randomUUID().toString();

            PasswordResetTokenEntity resetToken = PasswordResetTokenEntity.builder()
                    .token(token)
                    .email(email)
                    .expiresAt(LocalDateTime.now().plusMinutes(30))
                    .used(false)
                    .build();

            tokenRepo.save(resetToken);

            String subject = "GestAssoc — Password Reset Request";
            String body = "Hello " + user.getFirstName() + ",\n\n"
                    + "You requested a password reset for your account.\n\n"
                    + "Click the link below (valid for 30 minutes):\n\n"
                    + frontendUrl + "/reset-password?token=" + token + "\n\n"
                    + "If you did not request this, please ignore this email.\n\n"
                    + "— The GestAssoc Team";

            boolean sent = brevoEmailService.envoyerEmail(email, subject, body);
            if (sent) {
                log.info("sendResetEmail ok - email: {}", email);
            } else {
                log.error("sendResetEmail failed - email: {}", email);
                throw new RuntimeException("Failed to send reset email");
            }
        });
    }

    public void resetPassword(String token, String newPassword) {

        PasswordResetTokenEntity resetToken = tokenRepo.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or unknown reset token"));

        if (resetToken.isUsed()) {
            throw new IllegalArgumentException("This reset link has already been used");
        }

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("This reset link has expired — please request a new one");
        }

        userRepo.findByEmail(resetToken.getEmail()).ifPresentOrElse(
                user -> {
                    userService.changePassword(user.getId(), newPassword);
                    resetToken.setUsed(true);
                    tokenRepo.save(resetToken);
                    log.info("resetPassword ok - email: {}", resetToken.getEmail());
                },
                () -> { throw new ResourceNotFoundException("User", resetToken.getEmail()); }
        );
    }
}