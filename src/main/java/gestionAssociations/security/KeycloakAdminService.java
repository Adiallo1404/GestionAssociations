package gestionAssociations.security;

import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class KeycloakAdminService {

    @Value("${keycloak.auth-server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    private Keycloak getInstance() {
        return KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(realm)
                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .build();
    }

    public String createUser(String email, String firstName, String lastName,
                             String password, String role) {

        try (Keycloak kc = getInstance()) {
            RealmResource realmResource = kc.realm(realm);
            UsersResource usersResource = realmResource.users();

            List<UserRepresentation> existing = usersResource.search(email, true);
            if (!existing.isEmpty()) {
                throw new IllegalStateException("Keycloak user already exists for email: " + email);
            }

            UserRepresentation user = new UserRepresentation();
            user.setUsername(email);
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEnabled(true);
            user.setEmailVerified(true);

            Response response = usersResource.create(user);

            if (response.getStatus() != 201) {
                String body = response.readEntity(String.class);
                response.close();
                throw new RuntimeException(
                        "Keycloak user creation failed (status=" + response.getStatus() + "): " + body);
            }

            String userId = extractUserId(response);
            response.close();

            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(password);
            credential.setTemporary(false);
            usersResource.get(userId).resetPassword(credential);

            if (role != null && !role.isBlank()) {
                assignRealmRole(realmResource, usersResource, userId, role);
            }

            log.info("Keycloak user created: {} (id={}, role={})", email, userId, role);
            return userId;
        }
    }

    private void assignRealmRole(RealmResource realmResource, UsersResource usersResource,
                                 String userId, String role) {
        try {
            var roleRepresentation = realmResource.roles().get(role).toRepresentation();
            usersResource.get(userId).roles().realmLevel()
                    .add(Collections.singletonList(roleRepresentation));
        } catch (Exception e) {
            log.warn("Could not assign role '{}' to user {}: {}", role, userId, e.getMessage());
        }
    }

    private String extractUserId(Response response) {
        String location = response.getLocation().getPath();
        return location.substring(location.lastIndexOf('/') + 1);
    }

    public void resetPassword(String keycloakUserId, String newPassword) {
        try (Keycloak kc = getInstance()) {
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(newPassword);
            credential.setTemporary(false);
            kc.realm(realm).users().get(keycloakUserId).resetPassword(credential);
            log.info("Keycloak password reset for userId={}", keycloakUserId);
        }
    }

    public void deleteUser(String keycloakUserId) {
        try (Keycloak kc = getInstance()) {
            kc.realm(realm).users().get(keycloakUserId).remove();
        }
    }

    public void setEnabled(String keycloakUserId, boolean enabled) {
        try (Keycloak kc = getInstance()) {
            UserRepresentation user = kc.realm(realm).users().get(keycloakUserId).toRepresentation();
            user.setEnabled(enabled);
            kc.realm(realm).users().get(keycloakUserId).update(user);
        }
    }
}