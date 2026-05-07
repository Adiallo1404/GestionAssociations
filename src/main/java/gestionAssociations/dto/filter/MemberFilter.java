package gestionAssociations.dto.filter;


import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Set;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MemberFilter {

    String firstName;

    String lastName;

    String email;

    String phone;

    Boolean active;

    LocalDateTime membershipDate;

    LocalDateTime createdAt;

    Long associationId;

    Set<Long> associationIds;
}
