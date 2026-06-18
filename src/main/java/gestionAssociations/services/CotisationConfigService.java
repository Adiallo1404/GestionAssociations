package gestionAssociations.services;

import gestionAssociations.dto.CotisationConfigDto;

public interface CotisationConfigService {

    /**
     * Creates a new cotisation configuration for an association.
     * Throws an exception if a configuration already exists for the given association.
     *
     * @param dto the configuration data to create
     * @return the created configuration
     */
    CotisationConfigDto createConfig(CotisationConfigDto dto);

    /**
     * Updates the cotisation configuration of a given association.
     * Throws an exception if no configuration exists for the given association.
     *
     * @param associationId the ID of the association
     * @param dto           the updated configuration data
     * @return the updated configuration
     */
    CotisationConfigDto updateConfig(Long associationId, CotisationConfigDto dto);

    /**
     * Retrieves the cotisation configuration of a given association.
     * Throws an exception if no configuration exists for the given association.
     *
     * @param associationId the ID of the association
     * @return the configuration found
     */
    CotisationConfigDto getConfigByAssociation(Long associationId);

    /**
     * Deletes the cotisation configuration of a given association.
     * Throws an exception if no configuration exists for the given association.
     *
     * @param associationId the ID of the association
     */
    void deleteConfig(Long associationId);
}