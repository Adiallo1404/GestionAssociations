package gestionAssociations.services.impl;
import gestionAssociations.ai.tool.AiToolRegistry;
import gestionAssociations.dto.AiActionDecisionRequestDto;
import gestionAssociations.entity.*;
import gestionAssociations.enums.*;
import gestionAssociations.exception.AiActionConflictException;
import gestionAssociations.mapper.AiActionConfirmationMapper;
import gestionAssociations.repository.*;
import gestionAssociations.security.SecurityUtils;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
class AiActionConfirmationServiceImplTest {
    final AiActionConfirmationRepository confirmations = mock(AiActionConfirmationRepository.class);
    final AiToolExecutionRepository executions = mock(AiToolExecutionRepository.class);
    final SecurityUtils security = mock(SecurityUtils.class);
    final AiActionConfirmationServiceImpl service = new AiActionConfirmationServiceImpl(confirmations, executions,
            mock(AiActionConfirmationMapper.class), mock(AiToolRegistry.class), security, mock(EntityManager.class));
    final AiActionConfirmationEntity confirmation = new AiActionConfirmationEntity();
    final AiToolExecutionEntity execution = new AiToolExecutionEntity();
    @BeforeEach void setup() {
        execution.setId(28L); confirmation.setId(5L); confirmation.setToolExecution(execution);
        confirmation.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        when(security.getCurrentUserId()).thenReturn(30L);
        when(security.getCurrentUser()).thenReturn(new UserEntity());
        when(confirmations.findByIdAndToolExecutionMessageConversationUserIdAndToolExecutionMessageConversationAssociationId(5L,30L,1L)).thenReturn(Optional.of(confirmation));
        when(executions.findByIdAndMessageConversationUserIdAndMessageConversationAssociationId(28L,30L,1L)).thenReturn(Optional.of(execution));
        when(confirmations.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
    }
    @Test void alreadyApprovedCannotBeReplayed() {
        confirmation.setStatus(AiActionStatus.APPROVED);
        assertThatThrownBy(() -> service.decideConfirmation(1L,5L,AiActionDecisionRequestDto.builder().approved(true).build())).isInstanceOf(AiActionConflictException.class);
        verify(confirmations, never()).saveAndFlush(any());
    }
    @Test void expiredApprovalCancelsExecution() {
        confirmation.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        service.decideConfirmation(1L,5L,AiActionDecisionRequestDto.builder().approved(true).build());
        assertThat(confirmation.getStatus()).isEqualTo(AiActionStatus.EXPIRED);
        assertThat(execution.getStatus()).isEqualTo(AiToolExecutionStatus.CANCELLED);
    }
}
