package gestionAssociations.dto;

import gestionAssociations.entity.MemberHistoryEntity.StatutMembre;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberHistoryDto {

    Long id;

    StatutMembre ancienStatut;

    StatutMembre nouveauStatut;

    String motif;

    LocalDateTime dateChangement;

    Long memberId;

    Long associationId;

    Long modifieParId;
}