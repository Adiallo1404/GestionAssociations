package gestionAssociations.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAssociationRoleDto {

    private Long id;

    Long userId;

    Long associationId;

    Long roleId;

    String roleName;

    String associationName;
}
