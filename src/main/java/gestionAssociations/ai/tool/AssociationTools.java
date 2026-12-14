package gestionAssociations.ai.tool;

import gestionAssociations.dto.AssociationDto;
import gestionAssociations.enums.Permission;
import gestionAssociations.services.AssociationService;
import gestionAssociations.security.SecurityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AssociationTools {

    AssociationService associationService;
    SecurityUtils securityUtils;

    @Tool(
            name = "get_association_details",
            description = """
                    Retrieves general information about the current association,
                    including its name, description, city and creation date.
                    Use this tool when the user asks about their association.
                    """
    )
    public AssociationDetails getAssociationDetails(ToolContext toolContext) {

        Long associationId = getAssociationId(toolContext);

        securityUtils.checkPermission(
                associationId,
                Permission.ASSOCIATION_READ
        );

        AssociationDto association =
                associationService.getAssociationById(associationId);

        return new AssociationDetails(
                association.getId(),
                association.getName(),
                association.getDescription(),
                association.getCity(),
                association.getDateCreation() != null
                        ? association.getDateCreation().toString()
                        : null
        );
    }

    private Long getAssociationId(ToolContext toolContext) {

        if (toolContext == null) {
            throw new IllegalArgumentException(
                    "Tool context is required"
            );
        }

        Object associationId =
                toolContext.getContext().get("associationId");

        if (!(associationId instanceof Long id) || id <= 0) {
            throw new IllegalArgumentException(
                    "Invalid association context"
            );
        }

        return id;
    }

    public record AssociationDetails(
            Long id,
            String name,
            String description,
            String city,
            String dateCreation
    ) {
    }
}