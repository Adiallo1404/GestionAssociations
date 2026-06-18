package gestionAssociations.dto.filter;

import gestionAssociations.entity.UserEntity.GlobalRole;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserFilter {

    String email;

    String firstName;

    String lastName;

    Boolean active;

    // Filter by creation date range
    LocalDateTime dateCreationFrom;

    LocalDateTime dateCreationTo;

    Long associationId;

    GlobalRole globalRole;
}