package gestionAssociations.services;

import gestionAssociations.enums.AiReminderDeliveryStatus;

import java.util.UUID;

public interface AiReminderDeliveryService {

    DeliveryReservation reserve(
            Long associationId,
            Long executionId,
            Long memberId
    );

    void complete(
            Long associationId,
            Long deliveryId,
            AiReminderDeliveryStatus status,
            Long emailId,
            String providerMessageId,
            Integer providerHttpStatus,
            String errorCode
    );

    record DeliveryReservation(
            Long deliveryId,
            UUID idempotencyKey,
            AiReminderDeliveryStatus status,
            Long emailId,
            boolean acquired
    ) {
    }
}