package gestionAssociations.dto.filter;


import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserFilter {

    String email;

    String firstName;

    String keyword;

    String lastName;

    Boolean active;

    String globalRole;

    LocalDateTime dateCreation;

    Long associationId;


    String roleName;
}
