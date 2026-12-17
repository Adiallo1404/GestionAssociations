package gestionAssociations.dto.filter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class AssociationFilter {

    private String name;

    private String city;

    private Long parentAssociationId;

    private LocalDateTime dateCreationFrom;

    private LocalDateTime dateCreationTo;

    // Filters associations belonging to a specific admin user
    private Long userId;

}
