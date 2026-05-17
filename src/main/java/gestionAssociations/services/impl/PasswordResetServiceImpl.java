package gestionAssociations.services.impl;

import gestionAssociations.entity.PasswordResetTokenEntity;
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
    private final BrevoEmailServiceImpl        brevoEmailService; // remplace JavaMailSender

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    public void sendResetEmail(String email) {
        userRepo.findByEmail(email).ifPresent(user -> {

            tokenRepo.deleteByEmail(email);

            String token = UUID.randomUUID().toString();
            PasswordResetTokenEntity resetToken = new PasswordResetTokenEntity();
            resetToken.setToken(token);
            resetToken.setEmail(email);
            resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(30));
            resetToken.setUsed(false);
            tokenRepo.save(resetToken);

            String sujet = "GestAssoc — Réinitialisation de mot de passe";
            String contenu = "Bonjour " + user.getFirstName() + ",\n\n"
                    + "Vous avez demandé une réinitialisation de votre mot de passe.\n\n"
                    + "Cliquez sur le lien ci-dessous (valable 30 minutes) :\n\n"
                    + frontendUrl + "/reset-password?token=" + token + "\n\n"
                    + "Si vous n'avez pas fait cette demande, ignorez cet email.\n\n"
                    + "— L'équipe GestAssoc";

            boolean ok = brevoEmailService.envoyerEmail(email, sujet, contenu);
            if (ok) {
                log.info("Email envoyé à {}", email);
            } else {
                log.error("Erreur envoi email à {}", email);
                throw new RuntimeException("Erreur lors de l'envoi de l'email");
            }
        });
    }

    public void resetPassword(String token, String newPassword) {
        PasswordResetTokenEntity resetToken = tokenRepo.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token invalide ou inexistant"));

        if (resetToken.isUsed())
            throw new RuntimeException("Ce lien a déjà été utilisé");

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new RuntimeException("Ce lien a expiré, veuillez en demander un nouveau");

        userRepo.findByEmail(resetToken.getEmail()).ifPresentOrElse(
                user -> {
                    userService.changePassword(user.getId(), newPassword);
                    resetToken.setUsed(true);
                    tokenRepo.save(resetToken);
                    log.info("Mot de passe réinitialisé pour {}", resetToken.getEmail());
                },
                () -> { throw new RuntimeException("Utilisateur introuvable"); }
        );
    }
}