package gestionAssociations.ai.tool;

import gestionAssociations.enums.Permission;
import gestionAssociations.security.SecurityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AiToolRegistry {

    SecurityUtils securityUtils;

    Map<String, RegisteredTool> tools =
            new ConcurrentHashMap<>();

    /**
     * Registers a tool with its authorization and execution policy.
     */
    public void register(
            ToolCallback toolCallback,
            Set<Permission> requiredPermissions,
            ToolScope scope,
            boolean confirmationRequired) {

        Objects.requireNonNull(
                toolCallback, "Tool callback is required");

        String toolName =
                toolCallback.getToolDefinition().name();

        validateToolName(toolName);

        RegisteredTool registeredTool = new RegisteredTool(
                toolCallback,
                requiredPermissions,
                scope,
                confirmationRequired
        );

        RegisteredTool existing =
                tools.putIfAbsent(toolName, registeredTool);

        if (existing != null) {
            throw new IllegalStateException(
                    "AI tool already registered: " + toolName
            );
        }

        log.info(
                "AI tool registered - name: {}, scope: {}, permissions: {}, confirmationRequired: {}",
                toolName,
                scope,
                requiredPermissions,
                confirmationRequired
        );
    }

    /**
     * Retrieves a registered tool by name.
     */
    public RegisteredTool getTool(String toolName) {

        return findTool(toolName)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unknown AI tool: " + toolName
                        ));
    }

    /**
     * Finds a registered tool by name.
     */
    public Optional<RegisteredTool> findTool(String toolName) {

        validateToolName(toolName);

        return Optional.ofNullable(tools.get(toolName));
    }

    /**
     * Checks whether a tool is registered.
     */
    public boolean isRegistered(String toolName) {

        return toolName != null
                && tools.containsKey(toolName);
    }

    /**
     * Checks whether a tool requires human confirmation.
     */
    public boolean requiresConfirmation(String toolName) {

        return getTool(toolName).confirmationRequired();
    }

    /**
     * Checks whether the current user can execute a tool.
     */
    public boolean isAuthorized(
            String toolName,
            Long associationId) {

        RegisteredTool tool = getTool(toolName);

        if (tool.scope() == ToolScope.PLATFORM) {
            return associationId == null
                    && securityUtils.isSuperAdmin();
        }

        validateAssociationId(associationId);

        if (!securityUtils.hasAssociationAccess(associationId)) {
            return false;
        }

        Set<Permission> permissions =
                securityUtils.getAssociationPermissions(associationId);

        boolean associationAdmin =
                securityUtils.isAssociationAdmin(associationId);

        return isToolAllowed(
                tool,
                permissions,
                associationAdmin
        );
    }

    /**
     * Enforces authorization before tool execution.
     */
    public void checkAuthorization(
            String toolName,
            Long associationId) {

        if (!isAuthorized(toolName, associationId)) {

            log.warn(
                    "AI tool access denied - tool: {}, associationId: {}",
                    toolName,
                    associationId
            );

            throw new AccessDeniedException(
                    "Access to this AI tool is denied"
            );
        }
    }

    /**
     * Returns all registered tools for internal use.
     */
    public List<RegisteredTool> getRegisteredTools() {

        return tools.values()
                .stream()
                .sorted(Comparator.comparing(
                        RegisteredTool::name))
                .toList();
    }

    /**
     * Returns tools authorized within the current association.
     */
    public List<RegisteredTool> getAuthorizedTools(
            Long associationId) {

        validateAssociationId(associationId);

        securityUtils.checkAssociationAccess(associationId);

        Set<Permission> permissions =
                securityUtils.getAssociationPermissions(associationId);

        boolean associationAdmin =
                securityUtils.isAssociationAdmin(associationId);

        return getRegisteredTools()
                .stream()
                .filter(tool ->
                        isToolAllowed(
                                tool,
                                permissions,
                                associationAdmin
                        ))
                .toList();
    }

    /**
     * Returns platform-wide tools for super administrators.
     */
    public List<RegisteredTool> getAuthorizedPlatformTools() {

        securityUtils.checkSuperAdminAccess();

        return getRegisteredTools()
                .stream()
                .filter(tool ->
                        tool.scope() == ToolScope.PLATFORM)
                .toList();
    }

    /**
     * Returns authorized callbacks for an association.
     */
    public List<ToolCallback> getAuthorizedToolCallbacks(
            Long associationId) {

        return getAuthorizedTools(associationId)
                .stream()
                .map(RegisteredTool::callback)
                .toList();
    }

    /**
     * Returns authorized platform-wide callbacks.
     */
    public List<ToolCallback> getAuthorizedPlatformToolCallbacks() {

        return getAuthorizedPlatformTools()
                .stream()
                .map(RegisteredTool::callback)
                .toList();
    }

    /**
     * Returns authorized callbacks matching the requested tool names.
     */
    public List<ToolCallback> getAuthorizedToolCallbacks(
            Long associationId,
            List<String> toolNames) {

        Objects.requireNonNull(
                toolNames, "Tool names are required");

        validateAssociationId(associationId);

        securityUtils.checkAssociationAccess(associationId);

        Set<Permission> permissions =
                securityUtils.getAssociationPermissions(associationId);

        boolean associationAdmin =
                securityUtils.isAssociationAdmin(associationId);

        return toolNames.stream()
                .distinct()
                .map(this::getTool)
                .filter(tool ->
                        isToolAllowed(
                                tool,
                                permissions,
                                associationAdmin
                        ))
                .map(RegisteredTool::callback)
                .toList();
    }

    /**
     * Returns the number of registered tools.
     */
    public int count() {

        return tools.size();
    }

    private boolean isToolAllowed(
            RegisteredTool tool,
            Set<Permission> permissions,
            boolean associationAdmin) {

        if (tool.scope() == ToolScope.PLATFORM) {
            return false;
        }

        if (tool.scope() == ToolScope.ASSOCIATION_ADMIN
                && !associationAdmin) {
            return false;
        }

        return permissions.containsAll(
                tool.requiredPermissions());
    }

    private void validateAssociationId(Long associationId) {

        if (associationId == null || associationId <= 0) {
            throw new IllegalArgumentException(
                    "Association ID must be positive"
            );
        }
    }

    private void validateToolName(String toolName) {

        if (toolName == null || toolName.isBlank()) {
            throw new IllegalArgumentException(
                    "Tool name is required"
            );
        }

        if (!toolName.matches("[a-zA-Z0-9_-]{1,64}")) {
            throw new IllegalArgumentException(
                    "Invalid AI tool name"
            );
        }
    }

    /**
     * Defines the authorization scope of a tool.
     */
    public enum ToolScope {

        PERSONAL,
        ASSOCIATION,
        ASSOCIATION_ADMIN,
        PLATFORM
    }

    /**
     * Contains a tool callback and its authorization policy.
     */
    public record RegisteredTool(
            ToolCallback callback,
            Set<Permission> requiredPermissions,
            ToolScope scope,
            boolean confirmationRequired
    ) {

        public RegisteredTool {

            Objects.requireNonNull(
                    callback, "Tool callback is required");

            Objects.requireNonNull(
                    requiredPermissions, "Tool permissions are required");

            Objects.requireNonNull(
                    scope, "Tool scope is required");

            requiredPermissions =
                    Set.copyOf(requiredPermissions);

            if (scope != ToolScope.PLATFORM
                    && requiredPermissions.isEmpty()) {

                throw new IllegalArgumentException(
                        "At least one permission is required"
                );
            }

            if (scope == ToolScope.PLATFORM
                    && !requiredPermissions.isEmpty()) {

                throw new IllegalArgumentException(
                        "Platform tools must use global authorization"
                );
            }
        }

        public String name() {

            return callback.getToolDefinition().name();
        }

        public String description() {

            return callback.getToolDefinition().description();
        }

        public String inputSchema() {

            return callback.getToolDefinition().inputSchema();
        }
    }
}