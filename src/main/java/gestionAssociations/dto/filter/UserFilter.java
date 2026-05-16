package gestionAssociations.dto.filter;


import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserFilter {

    String email;

    String firstName;


    String lastName;

    Boolean active;

    LocalDateTime dateCreation;

    Long associationId;


    String roleName;
}
