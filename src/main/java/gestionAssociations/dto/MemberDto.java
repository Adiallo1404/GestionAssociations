package gestionAssociations.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberDto {

    Long id;

    String firstName;

    String lastName;

    String phone;

    String address;

    String email;

    String associationName;

    String postalAddress;

    Boolean active;

    Long associationId;

    LocalDateTime membershipDate;
}