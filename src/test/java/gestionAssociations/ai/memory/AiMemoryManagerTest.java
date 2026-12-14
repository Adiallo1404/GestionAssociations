package gestionAssociations.ai.memory;

import gestionAssociations.dto.AiMessageDto;
import gestionAssociations.enums.AiMessageRole;
import gestionAssociations.services.AiMessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AiMemoryManagerTest {

    private AiMessageService service;
    private AiMemoryManager memory;

    @BeforeEach
    void setUp() {

        service = mock(AiMessageService.class);
        memory = new AiMemoryManager(service);

        ReflectionTestUtils.setField(memory, "maxMessages", 30);
        ReflectionTestUtils.setField(memory, "maxContextTokens", 12000);
    }

    @Test
    void excludesFutureMessagesAndAvoidsDuplicatingCurrent() {

        LocalDateTime now = LocalDateTime.now();

        AiMessageDto firstUserMessage = createMessage(
                1L,
                AiMessageRole.USER,
                "first question",
                now.minusSeconds(2)
        );

        AiMessageDto previous = createMessage(
                2L,
                AiMessageRole.ASSISTANT,
                "previous",
                now.minusSeconds(1)
        );

        AiMessageDto current = createMessage(
                3L,
                AiMessageRole.USER,
                "current",
                now
        );

        AiMessageDto future = createMessage(
                4L,
                AiMessageRole.ASSISTANT,
                "future",
                now.plusSeconds(1)
        );

        when(service.getMessageById(1L, 1L, 3L))
                .thenReturn(current);

        when(service.getRecentMessages(1L, 1L, 30))
                .thenReturn(List.of(
                        firstUserMessage,
                        previous,
                        current,
                        future
                ));

        assertThat(memory.buildContext(1L, 1L, 3L))
                .extracting(message -> message.getText())
                .containsExactly(
                        "first question",
                        "previous",
                        "current"
                );

        verify(service).getMessageById(1L, 1L, 3L);
        verify(service).getRecentMessages(1L, 1L, 30);
    }

    @Test
    void removesLeadingAssistantMessages() {

        LocalDateTime now = LocalDateTime.now();

        AiMessageDto orphanAssistant = createMessage(
                1L,
                AiMessageRole.ASSISTANT,
                "orphan assistant",
                now.minusSeconds(1)
        );

        AiMessageDto current = createMessage(
                2L,
                AiMessageRole.USER,
                "current",
                now
        );

        when(service.getMessageById(1L, 1L, 2L))
                .thenReturn(current);

        when(service.getRecentMessages(1L, 1L, 30))
                .thenReturn(List.of(
                        orphanAssistant,
                        current
                ));

        assertThat(memory.buildContext(1L, 1L, 2L))
                .extracting(message -> message.getText())
                .containsExactly("current");
    }

    private AiMessageDto createMessage(
            Long id,
            AiMessageRole role,
            String content,
            LocalDateTime createdAt) {

        return AiMessageDto.builder()
                .id(id)
                .role(role)
                .content(content)
                .createdAt(createdAt)
                .build();
    }
}