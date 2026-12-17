package gestionAssociations.mapper;

import gestionAssociations.dto.ExchangeRateDto;
import gestionAssociations.entity.ExchangeRateEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface ExchangeRateMapper {

    ExchangeRateDto toDto(ExchangeRateEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    ExchangeRateEntity toEntity(ExchangeRateDto dto);
}