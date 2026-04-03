package gestionAssociations.services;

import gestionAssociations.dto.CotisationConfigDto;
import jakarta.validation.Valid;

public interface CotisationConfigService {


    CotisationConfigDto createConfig(@Valid CotisationConfigDto cotisationConfigDto);

    CotisationConfigDto updateConfig(Long associationId, @Valid CotisationConfigDto cotisationConfigDto);

    CotisationConfigDto getConfigByAssociation(Long associationId);

    CotisationConfigDto deleteConfig(Long associationId);
}
