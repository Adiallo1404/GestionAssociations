
package gestionAssociations.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import gestionAssociations.dto.AiActionConfirmationDto;
import gestionAssociations.entity.AiActionConfirmationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface AiActionConfirmationMapper {

    @Mapping(target = "toolExecutionId", source = "toolExecution.id")
    @Mapping(target = "decidedById", source = "decidedBy.id")
    @Mapping(
            target = "payload",
            source = "payload",
            qualifiedByName = "publicPayload"
    )
    AiActionConfirmationDto toDto(AiActionConfirmationEntity entity);

    @Named("publicPayload")
    default String publicPayload(String payload) {

        if (payload == null) {
            return null;
        }

        try {
            var node = new ObjectMapper().readTree(payload);

            if (!(node instanceof ObjectNode object)) {
                return null;
            }

            var recipients = object.remove("approvedRecipients");

            if (recipients != null && recipients.isArray()) {
                object.put("recipientCount", recipients.size());
            }

            return object.toString();

        } catch (JsonProcessingException exception) {
            return null;
        }
    }
}
