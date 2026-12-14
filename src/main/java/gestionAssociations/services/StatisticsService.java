package gestionAssociations.services;

import gestionAssociations.dto.AssociationStatisticsDto;
import gestionAssociations.dto.PersonalStatisticsDto;
import gestionAssociations.dto.PlatformStatisticsDto;

import java.time.LocalDate;

public interface StatisticsService {

    /**
     * Returns statistics for an association over the specified period.
     * Access is restricted to authorized association admins and super admins.
     */
    AssociationStatisticsDto getAssociationStatistics(
            Long associationId,
            LocalDate startDate,
            LocalDate endDate
    );

    /**
     * Returns personal statistics for the authenticated member.
     */
    PersonalStatisticsDto getPersonalStatistics(
            Long associationId,
            LocalDate startDate,
            LocalDate endDate
    );

    /**
     * Returns global platform statistics over the specified period.
     * Access is restricted to super admins.
     */
    PlatformStatisticsDto getPlatformStatistics(
            LocalDate startDate,
            LocalDate endDate
    );
}