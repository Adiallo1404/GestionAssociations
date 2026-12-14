package gestionAssociations.security;

import gestionAssociations.entity.UserEntity;
import gestionAssociations.enums.Permission;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.repository.UserAssociationRoleRepository;
import gestionAssociations.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final UserRepository userRepository;
    private final UserAssociationRoleRepository userAssociationRoleRepository;

    private Jwt getCurrentJwt() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            throw new InsufficientAuthenticationException(
                    "No authenticated user found"
            );
        }

        return jwtAuth.getToken();
    }

    public UserEntity getCurrentUser() {
        Jwt jwt = getCurrentJwt();

        String email = jwt.getClaim("email");

        if (email == null || email.isBlank()) {
            email = jwt.getClaim("preferred_username");
        }

        if (email == null || email.isBlank()) {
            throw new InsufficientAuthenticationException(
                    "Authenticated user identity is missing"
            );
        }

        String finalEmail = email;

        return userRepository.findByEmail(finalEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User", finalEmail));
    }

    private List<String> getCurrentRoles() {
        Jwt jwt = getCurrentJwt();

        Map<String, Object> realmAccess = jwt.getClaim("realm_access");

        if (realmAccess == null
                || !(realmAccess.get("roles") instanceof List<?> roles)) {
            return List.of();
        }

        return roles.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .map(role -> role.toUpperCase(Locale.ROOT))
                .distinct()
                .toList();
    }

    public boolean isSuperAdmin() {
        return getCurrentRoles().contains("SUPER_ADMIN");
    }

    public boolean isAdminOrSuperAdmin() {
        List<String> roles = getCurrentRoles();

        return roles.contains("ADMIN")
                || roles.contains("SUPER_ADMIN");
    }

    public boolean isUser() {
        return getCurrentRoles().contains("USER");
    }

    public boolean isAdmin() {
        List<String> roles = getCurrentRoles();

        return roles.contains("ADMIN")
                && !roles.contains("SUPER_ADMIN");
    }

    public UserEntity.GlobalRole getCurrentUserRole() {
        if (isSuperAdmin()) return UserEntity.GlobalRole.SUPER_ADMIN;
        if (isAdmin()) return UserEntity.GlobalRole.ADMIN;
        if (isUser()) return UserEntity.GlobalRole.USER;

        return null;
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public Long getCurrentMemberId() {
        UserEntity user = getCurrentUser();

        return user.getMember() != null
                ? user.getMember().getId()
                : null;
    }

    public Long getCurrentUserAssociationId() {
        return getCurrentUser().getUserAssociationRoles().stream()
                .findFirst()
                .map(role -> role.getAssociation().getId())
                .orElse(null);
    }

    /**
     * Checks whether the current user can access an association.
     */
    public boolean hasAssociationAccess(Long associationId) {
        validateAssociationId(associationId);

        if (isSuperAdmin()) {
            return true;
        }

        if (!isAdmin() && !isUser()) {
            return false;
        }

        return userAssociationRoleRepository
                .existsByUserIdAndAssociationId(
                        getCurrentUserId(),
                        associationId
                );
    }

    /**
     * Checks administrative access within a specific association.
     */
    public boolean isAssociationAdmin(Long associationId) {
        validateAssociationId(associationId);

        if (isSuperAdmin()) {
            return true;
        }

        if (!isAdmin()) {
            return false;
        }

        return userAssociationRoleRepository
                .existsByUserIdAndAssociationIdAndRoleNameIgnoreCase(
                        getCurrentUserId(),
                        associationId,
                        "ADMIN"
                );
    }

    /**
     * Returns the effective permissions within an association.
     */
    public Set<Permission> getAssociationPermissions(Long associationId) {
        validateAssociationId(associationId);

        if (isSuperAdmin()) {
            return Set.copyOf(EnumSet.allOf(Permission.class));
        }

        checkAssociationAccess(associationId);

        Set<Permission> permissions =
                userAssociationRoleRepository
                        .findPermissionsByUserIdAndAssociationId(
                                getCurrentUserId(),
                                associationId
                        );

        EnumSet<Permission> effectivePermissions =
                EnumSet.noneOf(Permission.class);

        effectivePermissions.addAll(permissions);

        // Restrict non-administrative users to authorized capabilities.
        if (!isAssociationAdmin(associationId)) {
            effectivePermissions.retainAll(getUserAllowedPermissions());
        }

        return Set.copyOf(effectivePermissions);
    }

    /**
     * Checks an effective permission within an association.
     */
    public boolean hasPermission(
            Long associationId,
            Permission permission) {

        validateAssociationId(associationId);

        if (permission == null) {
            throw new IllegalArgumentException("Permission is required");
        }

        if (isSuperAdmin()) {
            return true;
        }

        if (!hasAssociationAccess(associationId)) {
            return false;
        }

        if (!isAssociationAdmin(associationId)
                && !getUserAllowedPermissions().contains(permission)) {
            return false;
        }

        return userAssociationRoleRepository.hasPermission(
                getCurrentUserId(),
                associationId,
                permission
        );
    }

    /**
     * Enforces association access.
     */
    public void checkAssociationAccess(Long associationId) {
        if (!hasAssociationAccess(associationId)) {
            throw new AccessDeniedException(
                    "Access to this association is denied"
            );
        }
    }

    /**
     * Enforces administrative access within an association.
     */
    public void checkAssociationAdminAccess(Long associationId) {
        if (!isAssociationAdmin(associationId)) {
            throw new AccessDeniedException(
                    "Administrative access to this association is required"
            );
        }
    }

    /**
     * Enforces a specific permission within an association.
     */
    public void checkPermission(
            Long associationId,
            Permission permission) {

        if (!hasPermission(associationId, permission)) {
            throw new AccessDeniedException(
                    "Required permission is missing: " + permission.name()
            );
        }
    }

    /**
     * Restricts platform-wide operations to super administrators.
     */
    public void checkSuperAdminAccess() {
        if (!isSuperAdmin()) {
            throw new AccessDeniedException(
                    "Super administrator access is required"
            );
        }
    }

    private Set<Permission> getUserAllowedPermissions() {
        return EnumSet.of(
                Permission.AI_CHAT,
                Permission.ASSOCIATION_READ,
                Permission.MEMBER_READ,
                Permission.PERSONAL_PROFILE_READ,
                Permission.PERSONAL_STATISTICS_READ,
                Permission.PERSONAL_CONTRIBUTION_READ,
                Permission.GENERAL_REMINDER_SEND
        );
    }

    private void validateAssociationId(Long associationId) {
        if (associationId == null || associationId <= 0) {
            throw new IllegalArgumentException(
                    "Association ID must be positive"
            );
        }
    }
}