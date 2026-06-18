package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAssociationRoleDto {

    private Long id;

    private Long userId;

    private Long associationId;

    private Long roleId;

    // Populated from the role entity — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String roleName;

    // Populated from the association entity — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String associationName;
}