package gestionAssociations.dto.filter;

import gestionAssociations.enums.StatutMembre;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.AccessLevel;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MemberHistoryFilter {

    Long memberId;

    Long associationId;

    StatutMembre nouveauStatut;

    Long modifieParId;

    // Date range filter for the change date
    LocalDateTime dateChangementFrom;
    LocalDateTime dateChangementTo;

    Set<Long> associationIds;
}