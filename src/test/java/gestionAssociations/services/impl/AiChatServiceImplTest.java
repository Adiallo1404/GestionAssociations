package gestionAssociations.services.impl;

import gestionAssociations.ai.orchestrator.AiAgentOrchestrator;
import gestionAssociations.dto.AiChatRequestDto;
import gestionAssociations.enums.Permission;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.AiConversationService;
import gestionAssociations.services.AiMessageService;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class AiChatServiceImplTest {
    @Test void missingChatPermissionPreventsPersistence() {
        var conversations = mock(AiConversationService.class);
        var messages = mock(AiMessageService.class);
        var orchestrator = mock(AiAgentOrchestrator.class);
        var security = mock(SecurityUtils.class);
        var service = new AiChatServiceImpl(conversations, messages, orchestrator, security);
        doThrow(new AccessDeniedException("Denied")).when(security).checkPermission(1L, Permission.AI_CHAT);
        assertThatThrownBy(() -> service.chat(1L, AiChatRequestDto.builder().message("Hello").build()))
                .isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(conversations, messages, orchestrator);
    }
}
