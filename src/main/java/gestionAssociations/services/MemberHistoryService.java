package gestionAssociations.services;

import gestionAssociations.dto.MemberHistoryDto;
import gestionAssociations.entity.MemberHistoryEntity;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MemberHistoryService {

    MemberHistoryDto createHistory(@Valid MemberHistoryDto memberHistoryDto);

    MemberHistoryDto getHistoryById(Long id);

    MemberHistoryDto deleteHistory(Long id);

    Page<MemberHistoryDto> getHistoriesByFilters(Long memberId, Long associationId, MemberHistoryEntity.StatutMembre nouveauStatut, Long modifieParId, Pageable pageable);

}
