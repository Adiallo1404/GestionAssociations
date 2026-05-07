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

    String name;

    String city;

    LocalDateTime dateCreation;

    Long userId;
}
