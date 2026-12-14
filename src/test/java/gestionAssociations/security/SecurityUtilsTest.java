package gestionAssociations.security;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.enums.Permission;
import gestionAssociations.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
class SecurityUtilsTest {
    final UserRepository users = mock(UserRepository.class);
    final UserAssociationRoleRepository roles = mock(UserAssociationRoleRepository.class);
    final SecurityUtils security = new SecurityUtils(users, roles);
    void authenticate(String role) {
        var jwt = Jwt.withTokenValue("test").header("alg", "RS256").claim("email", "user@example.test")
                .claim("realm_access", Map.of("roles", List.of(role))).build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of()));
        var user = new UserEntity(); user.setId(7L);
        when(users.findByEmail("user@example.test")).thenReturn(Optional.of(user));
    }
    @AfterEach void clear() { SecurityContextHolder.clearContext(); }
    @Test void superAdminHasGlobalPermission() { authenticate("SUPER_ADMIN"); assertThat(security.hasPermission(2L, Permission.AI_CHAT)).isTrue(); }
    @Test void adminCannotAccessOtherAssociation() { authenticate("ADMIN"); assertThat(security.hasAssociationAccess(2L)).isFalse(); }
    @Test void adminRequiresLocalRole() { authenticate("ADMIN"); when(roles.existsByUserIdAndAssociationIdAndRoleNameIgnoreCase(7L, 1L, "ADMIN")).thenReturn(true); assertThat(security.isAssociationAdmin(1L)).isTrue(); assertThat(security.isAssociationAdmin(2L)).isFalse(); }
    @Test void userCannotReadUnpaidMembersEvenIfGranted() { authenticate("USER"); when(roles.existsByUserIdAndAssociationId(7L, 1L)).thenReturn(true); assertThat(security.hasPermission(1L, Permission.UNPAID_MEMBER_READ)).isFalse(); }
}
