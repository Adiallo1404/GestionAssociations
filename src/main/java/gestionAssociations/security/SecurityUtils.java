package gestionAssociations.security;

import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final UserRepository userRepository;

    // ✅ Récupère l'utilisateur connecté depuis le SecurityContext
    public UserEntity getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("Aucun utilisateur authentifié");
        }
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }

    // ✅ Vérifie si l'utilisateur connecté est SUPER_ADMIN
    public boolean isSuperAdmin() {
        return getCurrentUser().getGlobalRole() == UserEntity.GlobalRole.SUPER_ADMIN;
    }

    // ✅ Vérifie si l'utilisateur connecté est ADMIN ou SUPER_ADMIN
    public boolean isAdminOrSuperAdmin() {
        UserEntity.GlobalRole role = getCurrentUser().getGlobalRole();
        return role == UserEntity.GlobalRole.ADMIN || role == UserEntity.GlobalRole.SUPER_ADMIN;
    }

    // ✅ Vérifie si l'utilisateur connecté est un simple USER
    public boolean isUser() {
        return getCurrentUser().getGlobalRole() == UserEntity.GlobalRole.USER;
    }

    // ✅ Récupère le rôle de l'utilisateur connecté
    public UserEntity.GlobalRole getCurrentUserRole() {
        return getCurrentUser().getGlobalRole();
    }

    // ✅ Récupère l'ID de l'utilisateur connecté
    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    // ✅ Vérifie si l'utilisateur est ADMIN (strictement, pas SUPER_ADMIN)
    public boolean isAdmin() {
        return getCurrentUser().getGlobalRole() == UserEntity.GlobalRole.ADMIN;
    }

    // ✅ Retourne l'ID de l'association de l'admin connecté
    public Long getCurrentUserAssociationId() {
        return getCurrentUser().getUserAssociationRoles().stream()
                .findFirst()
                .map(role -> role.getAssociation().getId())
                .orElse(null);
    }
}