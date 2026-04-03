package gestionAssociations.dto;

import gestionAssociations.enums.Permission;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleDto {

    Long id;

    String name;

    String description;

    String externalReference;

    @Builder.Default
    Collection<Permission> permissions = new ArrayList<>();

    LocalDateTime creationDate;
    LocalDateTime modificationDate;

}
