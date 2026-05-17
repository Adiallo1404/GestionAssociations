package gestionAssociations.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

    Long id;

    Long  associationId;

    String email;

    String firstName;

    String lastName;

    LocalDateTime dateCreation;

    String globalRole;

    Boolean active;
}
