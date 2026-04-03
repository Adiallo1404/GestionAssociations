package gestionAssociations.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

    Long id;

    String email;

    String firstName;

    String lastName;

    String globalRole;

    Boolean active;
}
