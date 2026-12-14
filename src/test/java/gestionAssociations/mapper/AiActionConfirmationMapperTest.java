package gestionAssociations.mapper;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import static org.assertj.core.api.Assertions.assertThat;

class AiActionConfirmationMapperTest {
    @Test void hidesRecipientAddressesFromConfirmationPreview() {
        var mapper = Mappers.getMapper(AiActionConfirmationMapper.class);
        var result = mapper.publicPayload("{\"subject\":\"Reminder\",\"approvedRecipients\":[{\"memberId\":1,\"email\":\"private@example.com\"}]}");
        assertThat(result).contains("Reminder", "\"recipientCount\":1")
                .doesNotContain("private@example.com", "approvedRecipients");
    }
}
