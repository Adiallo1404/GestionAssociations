package gestionAssociations.security;

import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final UserRepository userRepository;

    private Jwt getCurrentJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            throw new InsufficientAuthenticationException("No authenticated user found");
        }
        return jwtAuth.getToken();
    }

    public UserEntity getCurrentUser() {
        Jwt jwt = getCurrentJwt();
        String email = jwt.getClaim("email");
        if (email == null) {
            email = jwt.getClaim("preferred_username");
        }
        String finalEmail = email;
        return userRepository.findByEmail(finalEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", finalEmail));
    }

    @SuppressWarnings("unchecked")
    private List<String> getCurrentRoles() {
        Jwt jwt = getCurrentJwt();
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess == null || realmAccess.get("roles") == null) {
            return List.of();
        }
        return (List<String>) realmAccess.get("roles");
    }

    public boolean isSuperAdmin() {
        return getCurrentRoles().contains("SUPER_ADMIN");
    }

    public boolean isAdminOrSuperAdmin() {
        List<String> roles = getCurrentRoles();
        return roles.contains("ADMIN") || roles.contains("SUPER_ADMIN");
    }

    public boolean isUser() {
        return getCurrentRoles().contains("USER");
    }

    public boolean isAdmin() {
        return getCurrentRoles().contains("ADMIN") && !getCurrentRoles().contains("SUPER_ADMIN");
    }

    public UserEntity.GlobalRole getCurrentUserRole() {
        if (isSuperAdmin()) return UserEntity.GlobalRole.SUPER_ADMIN;
        if (isAdmin())      return UserEntity.GlobalRole.ADMIN;
        if (isUser())       return UserEntity.GlobalRole.USER;
        return null;
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public Long getCurrentMemberId() {
        UserEntity user = getCurrentUser();
        return user.getMember() != null ? user.getMember().getId() : null;
    }

    public Long getCurrentUserAssociationId() {
        return getCurrentUser().getUserAssociationRoles().stream()
                .findFirst()
                .map(role -> role.getAssociation().getId())
                .orElse(null);
    }
}