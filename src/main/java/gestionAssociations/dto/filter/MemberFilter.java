package gestionAssociations.dto.filter;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MemberFilter {

    String firstName;

    String lastName;

    String email;

    String phone;

    Boolean active;

    // Filter by association (single) — takes precedence over associationIds when both are set
    Long associationId;

    // Filter by multiple associations — used internally by the service for role-based scoping
    Set<Long> associationIds;

    // Date range filter for membership date
    LocalDateTime membershipDateFrom;
    LocalDateTime membershipDateTo;

    // Date range filter for creation date
    LocalDateTime createdAtFrom;
    LocalDateTime createdAtTo;
}