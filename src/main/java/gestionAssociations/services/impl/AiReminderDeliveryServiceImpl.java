package gestionAssociations.services.impl;

import gestionAssociations.entity.AiReminderDeliveryEntity;
import gestionAssociations.entity.AiToolExecutionEntity;
import gestionAssociations.enums.AiReminderDeliveryStatus;
import gestionAssociations.enums.AiToolExecutionStatus;
import gestionAssociations.enums.Permission;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.repository.AiReminderDeliveryRepository;
import gestionAssociations.repository.AiToolExecutionRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.AiReminderDeliveryService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AiReminderDeliveryServiceImpl
        implements AiReminderDeliveryService {

    static final String GENERAL_REMINDER = "send_general_reminder";
    static final String PAYMENT_REMINDER = "send_payment_reminder";

    AiReminderDeliveryRepository aiReminderDeliveryRepository;
    AiToolExecutionRepository aiToolExecutionRepository;
    SecurityUtils securityUtils;
    EntityManager entityManager;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public DeliveryReservation reserve(
            Long associationId,
            Long executionId,
            Long memberId) {

        validateId(associationId, "Association");
        validateId(executionId, "Execution");
        validateId(memberId, "Member");

        securityUtils.checkAssociationAccess(associationId);

        securityUtils.checkPermission(
                associationId,
                Permission.AI_CHAT
        );


        AiToolExecutionEntity execution =
                aiToolExecutionRepository
                        .findByIdAndMessageConversationUserIdAndMessageConversationAssociationId(
                                executionId,
                                securityUtils.getCurrentUserId(),
                                associationId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "AI Tool Execution",
                                        executionId
                                )
                        );

        // Serialize reservations for the same execution.
        entityManager.refresh(
                execution,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (execution.getStatus() != AiToolExecutionStatus.RUNNING) {

            throw new IllegalStateException(
                    "AI tool execution is not running"
            );
        }

        checkReminderPermission(
                associationId,
                execution.getToolName()
        );

        var existing = aiReminderDeliveryRepository
                .findByToolExecutionIdAndMemberIdAndAssociationId(
                        executionId,
                        memberId,
                        associationId
                );

        if (existing.isPresent()) {

            log.warn(
                    "Duplicate reminder prevented - executionId: {}, memberId: {}",
                    executionId,
                    memberId
            );

            return toReservation(
                    existing.get(),
                    false
            );
        }

        UUID idempotencyKey = UUID.nameUUIDFromBytes(
                ("gestassoc:ai-reminder:"
                        + associationId + ":"
                        + executionId + ":"
                        + memberId)
                        .getBytes(StandardCharsets.UTF_8)
        );

        AiReminderDeliveryEntity delivery =
                AiReminderDeliveryEntity.builder()
                        .toolExecution(execution)
                        .associationId(associationId)
                        .memberId(memberId)
                        .idempotencyKey(idempotencyKey)
                        .status(AiReminderDeliveryStatus.PROCESSING)
                        .createdAt(LocalDateTime.now())
                        .build();

        delivery = aiReminderDeliveryRepository
                .saveAndFlush(delivery);

        log.info(
                "Reminder delivery reserved - deliveryId: {}, executionId: {}, memberId: {}",
                delivery.getId(),
                executionId,
                memberId
        );

        return toReservation(delivery, true);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void complete(
            Long associationId,
            Long deliveryId,
            AiReminderDeliveryStatus status,
            Long emailId,
            String providerMessageId,
            Integer providerHttpStatus,
            String errorCode) {

        validateId(associationId, "Association");
        validateId(deliveryId, "Delivery");

        securityUtils.checkAssociationAccess(associationId);

        if (status == null
                || status == AiReminderDeliveryStatus.PROCESSING) {

            throw new IllegalArgumentException(
                    "A terminal delivery status is required"
            );
        }

        if (emailId != null) {
            validateId(emailId, "Email");
        }

        AiReminderDeliveryEntity delivery =
                aiReminderDeliveryRepository
                        .findByIdForUpdate(
                                deliveryId,
                                associationId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "AI Reminder Delivery",
                                        deliveryId
                                )
                        );

        aiToolExecutionRepository
                .findByIdAndMessageConversationUserIdAndMessageConversationAssociationId(
                        delivery.getToolExecution().getId(),
                        securityUtils.getCurrentUserId(),
                        associationId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "AI Reminder Delivery",
                                deliveryId
                        )
                );

        if (delivery.getStatus()
                != AiReminderDeliveryStatus.PROCESSING) {

            throw new IllegalStateException(
                    "Reminder delivery is already completed"
            );
        }

        delivery.setStatus(status);
        delivery.setEmailId(emailId);
        delivery.setProviderMessageId(
                limitLength(providerMessageId)
        );
        delivery.setProviderHttpStatus(providerHttpStatus);
        delivery.setErrorCode(limitLength(errorCode));
        delivery.setCompletedAt(LocalDateTime.now());

        aiReminderDeliveryRepository.saveAndFlush(delivery);

        log.info(
                "Reminder delivery completed - deliveryId: {}, status: {}",
                deliveryId,
                status
        );
    }

    private void checkReminderPermission(
            Long associationId,
            String toolName) {

        securityUtils.checkPermission(
                associationId,
                Permission.MEMBER_READ
        );

        switch (toolName) {

            case GENERAL_REMINDER ->

                    securityUtils.checkPermission(
                            associationId,
                            Permission.GENERAL_REMINDER_SEND
                    );

            case PAYMENT_REMINDER -> {

                securityUtils.checkAssociationAdminAccess(associationId);
                securityUtils.checkPermission(associationId, Permission.AI_ADMINISTRATIVE_ACTION_APPROVE);

                securityUtils.checkPermission(
                        associationId,
                        Permission.PAYMENT_REMINDER_SEND
                );

                securityUtils.checkPermission(
                        associationId,
                        Permission.UNPAID_MEMBER_READ
                );

                securityUtils.checkPermission(
                        associationId,
                        Permission.CONTRIBUTION_READ
                );
            }

            default -> throw new IllegalArgumentException(
                    "Unsupported reminder execution"
            );
        }
    }

    private DeliveryReservation toReservation(
            AiReminderDeliveryEntity delivery,
            boolean acquired) {

        return new DeliveryReservation(
                delivery.getId(),
                delivery.getIdempotencyKey(),
                delivery.getStatus(),
                delivery.getEmailId(),
                acquired
        );
    }

    private void validateId(Long id, String name) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    name + " ID must be positive"
            );
        }
    }

    private String limitLength(String value) {

        if (value == null || value.length() <= 255) {
            return value;
        }

        return value.substring(0, 255);
    }
}