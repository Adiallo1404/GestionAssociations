package gestionAssociations.services;

import gestionAssociations.dto.MemberDto;
import gestionAssociations.dto.filter.MemberFilter;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MemberService {

    MemberDto createMember(@Valid MemberDto memberDto);

    MemberDto updateMember(Long id, @Valid MemberDto memberDto);

    MemberDto getMemberById(Long id);

    MemberDto deleteMember(Long id);

    Page<MemberDto> getMembersByFilters(MemberFilter filter, Pageable pageable);
}
