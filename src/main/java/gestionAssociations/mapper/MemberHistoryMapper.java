package gestionAssociations.mapper;

import gestionAssociations.dto.MemberHistoryDto;
import gestionAssociations.entity.MemberHistoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MemberHistoryMapper {

    @Mapping(source = "member.id",                              target = "memberId")
    @Mapping(source = "association.id",                         target = "associationId")
    @Mapping(source = "modifiePar.id",                          target = "modifieParId")
    @Mapping(source = "modifiePar.firstName",                   target = "modifieParNom")
    MemberHistoryDto toDto(MemberHistoryEntity entity);

    // History records are immutable: no updateEntity method is provided
    @Mapping(target = "id",              ignore = true)
    @Mapping(target = "dateChangement",  ignore = true)
    @Mapping(target = "member",          ignore = true)
    @Mapping(target = "association",     ignore = true)
    @Mapping(target = "modifiePar",      ignore = true)
    MemberHistoryEntity toEntity(MemberHistoryDto dto);
}