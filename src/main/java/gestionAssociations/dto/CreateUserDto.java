package gestionAssociations.dto;

import gestionAssociations.entity.UserEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserDto {

    @NotBlank
    private String email;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    private UserEntity.GlobalRole globalRole;

    @NotBlank
    @Size(min = 6)
    private String password;

    Long associationId;
    Long roleId;
}
