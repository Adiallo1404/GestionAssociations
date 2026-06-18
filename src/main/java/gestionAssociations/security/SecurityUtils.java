package gestionAssociations.security;

import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final UserRepository userRepository;

    // Retrieves the currently authenticated user from the security context
    public UserEntity getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new InsufficientAuthenticationException("No authenticated user found");
        }
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }

    public boolean isSuperAdmin() {
        return getCurrentUser().getGlobalRole() == UserEntity.GlobalRole.SUPER_ADMIN;
    }

    public boolean isAdminOrSuperAdmin() {
        UserEntity.GlobalRole role = getCurrentUser().getGlobalRole();
        return role == UserEntity.GlobalRole.ADMIN || role == UserEntity.GlobalRole.SUPER_ADMIN;
    }

    public boolean isUser() {
        return getCurrentUser().getGlobalRole() == UserEntity.GlobalRole.USER;
    }

    public UserEntity.GlobalRole getCurrentUserRole() {
        return getCurrentUser().getGlobalRole();
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    // Checks for ADMIN strictly — excludes SUPER_ADMIN
    public boolean isAdmin() {
        return getCurrentUser().getGlobalRole() == UserEntity.GlobalRole.ADMIN;
    }

    // Returns the association ID of the current admin — assumes a single association per admin
    public Long getCurrentUserAssociationId() {
        return getCurrentUser().getUserAssociationRoles().stream()
                .findFirst()
                .map(role -> role.getAssociation().getId())
                .orElse(null);
    }
}