package gestionAssociations.services.impl;
import gestionAssociations.entity.*;
import gestionAssociations.enums.*;
import gestionAssociations.repository.*;
import gestionAssociations.security.SecurityUtils;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
class AiReminderDeliveryServiceImplTest {
    @Test void existingReservationCannotSendAgain() {
        var deliveries = mock(AiReminderDeliveryRepository.class);
        var executions = mock(AiToolExecutionRepository.class);
        var security = mock(SecurityUtils.class);
        var service = new AiReminderDeliveryServiceImpl(deliveries, executions, security, mock(EntityManager.class));
        var execution = new AiToolExecutionEntity(); execution.setId(28L); execution.setToolName("send_payment_reminder"); execution.setStatus(AiToolExecutionStatus.RUNNING);
        when(security.getCurrentUserId()).thenReturn(30L);
        when(executions.findByIdAndMessageConversationUserIdAndMessageConversationAssociationId(28L,30L,1L)).thenReturn(Optional.of(execution));
        var existing = AiReminderDeliveryEntity.builder().id(1L).status(AiReminderDeliveryStatus.ACCEPTED).idempotencyKey(UUID.randomUUID()).emailId(80L).build();
        when(deliveries.findByToolExecutionIdAndMemberIdAndAssociationId(28L,1L,1L)).thenReturn(Optional.of(existing));
        var result = service.reserve(1L,28L,1L);
        assertThat(result.acquired()).isFalse(); assertThat(result.emailId()).isEqualTo(80L);
        verify(deliveries, never()).saveAndFlush(any());
    }
    @Test void generalReminderReservationDoesNotRequireAdmin() {
        var deliveries = mock(AiReminderDeliveryRepository.class);
        var executions = mock(AiToolExecutionRepository.class);
        var security = mock(SecurityUtils.class);
        var service = new AiReminderDeliveryServiceImpl(deliveries, executions, security, mock(EntityManager.class));
        var execution = new AiToolExecutionEntity();
        execution.setId(28L); execution.setToolName("send_general_reminder"); execution.setStatus(AiToolExecutionStatus.RUNNING);
        when(security.getCurrentUserId()).thenReturn(29L);
        when(executions.findByIdAndMessageConversationUserIdAndMessageConversationAssociationId(28L,29L,1L)).thenReturn(Optional.of(execution));
        var existing = AiReminderDeliveryEntity.builder().id(1L).status(AiReminderDeliveryStatus.ACCEPTED).idempotencyKey(UUID.randomUUID()).build();
        when(deliveries.findByToolExecutionIdAndMemberIdAndAssociationId(28L,1L,1L)).thenReturn(Optional.of(existing));
        assertThat(service.reserve(1L,28L,1L).acquired()).isFalse();
        verify(security).checkPermission(1L, Permission.GENERAL_REMINDER_SEND);
        verify(security, never()).checkAssociationAdminAccess(anyLong());
        verify(security, never()).checkPermission(1L, Permission.AI_ADMINISTRATIVE_ACTION_APPROVE);
    }
}
