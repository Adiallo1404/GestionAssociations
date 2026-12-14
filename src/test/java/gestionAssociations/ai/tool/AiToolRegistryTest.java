package gestionAssociations.ai.tool;

import gestionAssociations.enums.Permission;
import gestionAssociations.security.SecurityUtils;
import org.junit.jupiter.api.*;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.security.access.AccessDeniedException;
import java.util.Set;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AiToolRegistryTest {
    SecurityUtils security;
    AiToolRegistry registry;
    ToolCallback callback;
    @BeforeEach void setup() {
        security = mock(SecurityUtils.class);
        registry = new AiToolRegistry(security);
        callback = mock(ToolCallback.class);
        when(callback.getToolDefinition()).thenReturn(ToolDefinition.builder()
                .name("reminder").description("Reminder").inputSchema("{}").build());
        registry.register(callback, Set.of(Permission.MEMBER_READ), AiToolRegistry.ToolScope.ASSOCIATION_ADMIN, true);
    }
    @Test void duplicateRegistrationRejected() {
        assertThatThrownBy(() -> registry.register(callback, Set.of(Permission.MEMBER_READ),
                AiToolRegistry.ToolScope.ASSOCIATION_ADMIN, true)).isInstanceOf(IllegalStateException.class);
    }
    @Test void confirmationRequired() { assertThat(registry.requiresConfirmation("reminder")).isTrue(); }
    @Test void crossAssociationDenied() {
        assertThatThrownBy(() -> registry.checkAuthorization("reminder", 2L)).isInstanceOf(AccessDeniedException.class);
    }
    @Test void nonAdminDeniedEvenWithPermission() {
        when(security.hasAssociationAccess(1L)).thenReturn(true);
        when(security.getAssociationPermissions(1L)).thenReturn(Set.of(Permission.MEMBER_READ));
        assertThat(registry.isAuthorized("reminder", 1L)).isFalse();
    }
    @Test void adminWithPermissionAllowed() {
        when(security.hasAssociationAccess(1L)).thenReturn(true);
        when(security.isAssociationAdmin(1L)).thenReturn(true);
        when(security.getAssociationPermissions(1L)).thenReturn(Set.of(Permission.MEMBER_READ));
        assertThat(registry.isAuthorized("reminder", 1L)).isTrue();
    }
    @Test void unknownToolRejected() { assertThatThrownBy(() -> registry.getTool("unknown")).isInstanceOf(IllegalArgumentException.class); }
    @Test void generalReminderRequiresPermissionButNotAdmin() {
        var general = mock(ToolCallback.class);
        when(general.getToolDefinition()).thenReturn(ToolDefinition.builder()
                .name("send_general_reminder").description("General reminder").inputSchema("{}").build());
        registry.register(general, Set.of(Permission.GENERAL_REMINDER_SEND, Permission.MEMBER_READ),
                AiToolRegistry.ToolScope.ASSOCIATION, true);
        when(security.hasAssociationAccess(1L)).thenReturn(true);
        when(security.getAssociationPermissions(1L)).thenReturn(Set.of(Permission.MEMBER_READ));
        assertThat(registry.isAuthorized("send_general_reminder", 1L)).isFalse();
        when(security.getAssociationPermissions(1L)).thenReturn(Set.of(Permission.MEMBER_READ, Permission.GENERAL_REMINDER_SEND));
        assertThat(registry.isAuthorized("send_general_reminder", 1L)).isTrue();
        assertThat(registry.requiresConfirmation("send_general_reminder")).isTrue();
        assertThat(registry.isAuthorized("send_general_reminder", 2L)).isFalse();
    }
}
