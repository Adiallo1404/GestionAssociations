package gestionAssociations.ai.tool;

import com.fasterxml.jackson.databind.ObjectMapper;
import gestionAssociations.dto.*;
import gestionAssociations.services.*;
import gestionAssociations.security.SecurityUtils;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.*;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.data.domain.PageImpl;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReminderToolsTest {
    final ObjectMapper json = new ObjectMapper();
    final EmailEnvoyeService emails = mock(EmailEnvoyeService.class);
    final MemberService members = mock(MemberService.class);
    ValidatorFactory factory;
    ReminderTools tools;
    @BeforeEach void setup() {
        factory = Validation.buildDefaultValidatorFactory();
        tools = new ReminderTools(emails, members, mock(CotisationService.class), mock(SecurityUtils.class), factory.getValidator(), json);
        when(members.getMembersByFilters(any(), any())).thenReturn(new PageImpl<>(List.of(
                MemberDto.builder().id(1L).associationId(1L).active(true).email("member@example.test").build())));
    }
    @AfterEach void close() { factory.close(); }
    ToolContext context(String snapshot) throws Exception {
        return new ToolContext(Map.of("associationId", 1L, "executionId", 2L, "approvedRecipients", json.readTree(snapshot)));
    }
    @Test void numericSnapshotRoundTrip() throws Exception {
        when(emails.sendAiReminder(any(), eq(2L), eq(1L))).thenReturn(EmailEnvoyeDto.builder().id(3L).statutEnvoi("SUCCES").build());
        var result = tools.sendGeneralReminder("Subject", "Body", context("[{\"memberId\":1,\"email\":\"member@example.test\"}]"));
        assertThat(result.successful()).isEqualTo(1);
        verify(emails).sendAiReminder(any(), eq(2L), eq(1L));
    }
    @Test void changedEmailBlocksAllDelivery() throws Exception {
        var ctx = context("[{\"memberId\":1,\"email\":\"other@example.test\"}]");
        assertThatThrownBy(() -> tools.sendGeneralReminder("Subject", "Body", ctx)).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(emails);
    }
    @Test void missingApprovalBlocksDelivery() {
        var ctx = new ToolContext(Map.of("associationId", 1L, "executionId", 2L));
        assertThatThrownBy(() -> tools.sendGeneralReminder("Subject", "Body", ctx)).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(emails);
    }
}
