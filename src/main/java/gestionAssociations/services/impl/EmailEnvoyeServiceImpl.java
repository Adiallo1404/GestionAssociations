
package gestionAssociations.services.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import gestionAssociations.dto.EmailEnvoyeDto;
import gestionAssociations.dto.MemberDto;
import gestionAssociations.dto.filter.EmailEnvoyeFilter;
import gestionAssociations.entity.AiActionConfirmationEntity;
import gestionAssociations.entity.AiToolExecutionEntity;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.EmailEnvoyeEntity;
import gestionAssociations.enums.AiActionStatus;
import gestionAssociations.enums.AiReminderDeliveryStatus;
import gestionAssociations.enums.AiToolExecutionStatus;
import gestionAssociations.enums.Permission;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.EmailEnvoyeMapper;
import gestionAssociations.repository.AiToolExecutionRepository;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.EmailEnvoyeRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.AiReminderDeliveryService;
import gestionAssociations.services.EmailEnvoyeService;
import gestionAssociations.services.MemberService;
import gestionAssociations.utils.ValidationUtils;
import jakarta.persistence.EntityManager;
import jakarta.validation.Validator;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailEnvoyeServiceImpl implements EmailEnvoyeService {

    static final String EMAIL = "EmailEnvoye";
    static final String ASSOCIATION = "Association";

    static final String SUCCES = "SUCCES";
    static final String ECHEC = "ECHEC";
    static final String UNKNOWN = "UNKNOWN";

    static final String GENERAL_REMINDER = "send_general_reminder";
    static final String PAYMENT_REMINDER = "send_payment_reminder";

    EmailEnvoyeRepository emailEnvoyeRepository;
    AssociationRepository associationRepository;
    AiToolExecutionRepository aiToolExecutionRepository;
    EmailEnvoyeMapper emailEnvoyeMapper;
    SecurityUtils securityUtils;
    BrevoEmailServiceImpl brevoEmailService;
    AiReminderDeliveryService aiReminderDeliveryService;
    MemberService memberService;
    ObjectMapper objectMapper;
    Validator validator;
    TransactionTemplate transactionTemplate;
    EntityManager entityManager;

    @NonFinal
    @Value("${app.mail.destinataire-contact}")
    String destinataireContact;

    @Override
    public EmailEnvoyeDto sendEmail(EmailEnvoyeDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Email data is required"
            );
        }

        ValidationUtils.validateEmail(dto.getDestinataire());

        Long associationId = dto.getAssociationId();

        securityUtils.checkAssociationAdminAccess(associationId);

        AssociationEntity association =
                getAssociationOrThrow(associationId);

        EmailEnvoyeEntity entity =
                prepareEmailEntity(dto, association);

        String statut = sendEmailViaBrevo(
                dto.getDestinataire(),
                dto.getSujet(),
                dto.getContenu()
        );

        entity.setStatutEnvoi(statut);

        EmailEnvoyeEntity saved =
                emailEnvoyeRepository.save(entity);

        log.info(
                "sendEmail completed - id: {}, associationId: {}, status: {}",
                saved.getId(),
                associationId,
                statut
        );

        return emailEnvoyeMapper.toDto(saved);
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public EmailEnvoyeDto sendAiReminder(
            EmailEnvoyeDto dto,
            Long executionId,
            Long memberId) {

        validateAiReminderRequest(dto, executionId, memberId);

        Long associationId = dto.getAssociationId();

        transactionTemplate.executeWithoutResult(status ->
                validateAiReminderExecution(
                        dto,
                        executionId,
                        memberId
                )
        );

        // Commit the reservation before contacting the provider.
        AiReminderDeliveryService.DeliveryReservation reservation =
                aiReminderDeliveryService.reserve(
                        associationId,
                        executionId,
                        memberId
                );

        if (!reservation.acquired()) {

            log.warn(
                    "Duplicate reminder blocked - executionId: {}, memberId: {}",
                    executionId,
                    memberId
            );

            return buildExistingDeliveryResponse(
                    dto,
                    reservation
            );
        }

        BrevoEmailServiceImpl.EmailDeliveryResult delivery;

        try {

            // Revalidate authorization immediately before submission.
            transactionTemplate.executeWithoutResult(status ->
                    validateAiReminderExecution(
                            dto,
                            executionId,
                            memberId
                    )
            );

        } catch (RuntimeException exception) {

            aiReminderDeliveryService.complete(
                    associationId,
                    reservation.deliveryId(),
                    AiReminderDeliveryStatus.REJECTED,
                    null,
                    null,
                    null,
                    "PRE_SEND_VALIDATION_FAILED"
            );

            throw exception;
        }

        try {

            delivery = brevoEmailService.envoyerEmail(
                    dto.getDestinataire(),
                    dto.getSujet(),
                    dto.getContenu(),
                    reservation.idempotencyKey()
            );

        } catch (RuntimeException exception) {

            aiReminderDeliveryService.complete(
                    associationId,
                    reservation.deliveryId(),
                    AiReminderDeliveryStatus.UNKNOWN,
                    null,
                    null,
                    null,
                    "PROVIDER_EXECUTION_ERROR"
            );

            throw exception;
        }

        AiReminderDeliveryStatus deliveryStatus =
                switch (delivery.status()) {

                    case ACCEPTED ->
                            AiReminderDeliveryStatus.ACCEPTED;

                    case REJECTED ->
                            AiReminderDeliveryStatus.REJECTED;

                    case UNKNOWN ->
                            AiReminderDeliveryStatus.UNKNOWN;
                };

        String statut = resolveEmailStatus(deliveryStatus);

        EmailEnvoyeDto saved;

        try {

            // Persist the email independently of the agent workflow.
            saved = Objects.requireNonNull(
                    transactionTemplate.execute(status -> {

                        AssociationEntity association =
                                getAssociationOrThrow(associationId);

                        EmailEnvoyeEntity entity =
                                prepareEmailEntity(dto, association);

                        entity.setStatutEnvoi(statut);

                        return emailEnvoyeMapper.toDto(
                                emailEnvoyeRepository.saveAndFlush(entity)
                        );
                    })
            );

        } catch (RuntimeException exception) {

            aiReminderDeliveryService.complete(
                    associationId,
                    reservation.deliveryId(),
                    deliveryStatus,
                    null,
                    delivery.messageId(),
                    delivery.httpStatus(),
                    "EMAIL_PERSISTENCE_FAILED"
            );

            throw exception;
        }

        aiReminderDeliveryService.complete(
                associationId,
                reservation.deliveryId(),
                deliveryStatus,
                saved.getId(),
                delivery.messageId(),
                delivery.httpStatus(),
                delivery.errorCode()
        );

        log.info(
                "sendAiReminder completed - id: {}, executionId: {}, associationId: {}, memberId: {}, status: {}",
                saved.getId(),
                executionId,
                associationId,
                memberId,
                statut
        );

        return saved;
    }

    private void validateAiReminderExecution(
            EmailEnvoyeDto dto,
            Long executionId,
            Long memberId) {

        Long associationId = dto.getAssociationId();
        Long userId = securityUtils.getCurrentUserId();

        securityUtils.checkAssociationAccess(associationId);

        securityUtils.checkPermission(
                associationId,
                Permission.AI_CHAT
        );

        securityUtils.checkPermission(
                associationId,
                Permission.MEMBER_READ
        );

        AiToolExecutionEntity execution =
                aiToolExecutionRepository
                        .findByIdAndMessageConversationUserIdAndMessageConversationAssociationId(
                                executionId,
                                userId,
                                associationId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "AI Tool Execution",
                                        executionId
                                )
                        );

        if (execution.getStatus()
                != AiToolExecutionStatus.RUNNING) {

            throw new IllegalStateException(
                    "AI reminder execution is not running"
            );
        }

        checkReminderPermissions(
                associationId,
                execution.getToolName()
        );

        validateReminderApproval(
                associationId,
                execution,
                userId
        );

        validateApprovedPayload(
                execution.getArguments(),
                dto,
                memberId
        );

        validateReminderMember(
                associationId,
                memberId,
                dto.getDestinataire()
        );

        getAssociationOrThrow(associationId);
    }

    private EmailEnvoyeDto buildExistingDeliveryResponse(
            EmailEnvoyeDto dto,
            AiReminderDeliveryService.DeliveryReservation reservation) {

        return EmailEnvoyeDto.builder()
                .id(reservation.emailId())
                .nomExpediteur(dto.getNomExpediteur())
                .destinataire(dto.getDestinataire())
                .sujet(dto.getSujet())
                .contenu(dto.getContenu())
                .associationId(dto.getAssociationId())
                .statutEnvoi(
                        resolveEmailStatus(reservation.status())
                )
                .build();
    }

    private String resolveEmailStatus(
            AiReminderDeliveryStatus status) {

        return switch (status) {

            case ACCEPTED -> SUCCES;

            case REJECTED -> ECHEC;

            case PROCESSING, UNKNOWN -> UNKNOWN;
        };
    }

    private void validateAiReminderRequest(
            EmailEnvoyeDto dto,
            Long executionId,
            Long memberId) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Email data is required"
            );
        }

        if (executionId == null || executionId <= 0) {
            throw new IllegalArgumentException(
                    "A valid AI execution ID is required"
            );
        }

        if (memberId == null || memberId <= 0) {
            throw new IllegalArgumentException(
                    "A valid member ID is required"
            );
        }

        if (dto.getAssociationId() == null
                || dto.getAssociationId() <= 0) {

            throw new IllegalArgumentException(
                    "A valid association ID is required"
            );
        }

        if (!validator.validate(dto).isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid reminder email data"
            );
        }

        ValidationUtils.validateEmail(dto.getDestinataire());

        if (dto.getSujet() == null
                || dto.getSujet().isBlank()
                || dto.getSujet().contains("\r")
                || dto.getSujet().contains("\n")) {

            throw new IllegalArgumentException(
                    "Invalid reminder subject"
            );
        }

        if (dto.getContenu() == null
                || dto.getContenu().isBlank()) {

            throw new IllegalArgumentException(
                    "Reminder content is required"
            );
        }
    }

    private void checkReminderPermissions(
            Long associationId,
            String toolName) {

        securityUtils.checkAssociationAccess(associationId);

        switch (toolName) {

            case GENERAL_REMINDER ->

                    securityUtils.checkPermission(
                            associationId,
                            Permission.GENERAL_REMINDER_SEND
                    );

            case PAYMENT_REMINDER -> {

                securityUtils.checkAssociationAdminAccess(
                        associationId
                );

                securityUtils.checkPermission(
                        associationId,
                        Permission.AI_ADMINISTRATIVE_ACTION_APPROVE
                );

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

            default -> throw new AccessDeniedException(
                    "Unsupported AI reminder action"
            );
        }
    }

    private void validateReminderApproval(
            Long associationId,
            AiToolExecutionEntity execution,
            Long userId) {

        // Use the persisted confirmation instead of the redacted public DTO.
        AiActionConfirmationEntity confirmation =
                loadInternalConfirmation(
                        associationId,
                        execution.getId(),
                        userId
                );

        if (confirmation.getStatus()
                != AiActionStatus.APPROVED) {

            throw new AccessDeniedException(
                    "An approved reminder confirmation is required"
            );
        }

        if (confirmation.getDecidedBy() == null
                || !Objects.equals(
                confirmation.getDecidedBy().getId(),
                userId
        )) {

            throw new AccessDeniedException(
                    "Reminder was not approved by the current user"
            );
        }

        if (confirmation.getDecidedAt() == null) {

            throw new AccessDeniedException(
                    "Reminder approval timestamp is missing"
            );
        }

        if (confirmation.getExpiresAt() == null
                || !confirmation.getExpiresAt()
                .isAfter(LocalDateTime.now())) {

            throw new AccessDeniedException(
                    "Reminder confirmation has expired"
            );
        }

        if (!Objects.equals(
                confirmation.getActionName(),
                execution.getToolName())) {

            throw new AccessDeniedException(
                    "Approved reminder action does not match"
            );
        }

        if (confirmation.getPayload() == null
                || !Objects.equals(
                confirmation.getPayload(),
                execution.getArguments()
        )) {

            throw new AccessDeniedException(
                    "Approved reminder payload does not match"
            );
        }

        log.debug(
                "Reminder approval verified - confirmationId: {}, executionId: {}, associationId: {}",
                confirmation.getId(),
                execution.getId(),
                associationId
        );
    }

    private AiActionConfirmationEntity loadInternalConfirmation(
            Long associationId,
            Long executionId,
            Long userId) {

        return entityManager.createQuery(
                        """
                        SELECT confirmation
                        FROM AiActionConfirmationEntity confirmation
                        JOIN confirmation.toolExecution execution
                        JOIN execution.message message
                        JOIN message.conversation conversation
                        WHERE execution.id = :executionId
                          AND conversation.user.id = :userId
                          AND conversation.association.id = :associationId
                        """,
                        AiActionConfirmationEntity.class
                )
                .setParameter("executionId", executionId)
                .setParameter("userId", userId)
                .setParameter("associationId", associationId)
                .getResultStream()
                .findFirst()
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "An authorized reminder confirmation is required"
                        )
                );
    }

    private void validateApprovedPayload(
            String arguments,
            EmailEnvoyeDto dto,
            Long memberId) {

        JsonNode payload;

        try {

            payload = objectMapper.readTree(arguments);

        } catch (JsonProcessingException exception) {

            throw new IllegalStateException(
                    "Invalid approved reminder payload",
                    exception
            );
        }

        if (payload == null || !payload.isObject()) {
            throw new IllegalStateException(
                    "Invalid approved reminder payload"
            );
        }

        if (!Objects.equals(
                payload.path("subject").asText(null),
                dto.getSujet())) {

            throw new AccessDeniedException(
                    "Email subject does not match the approved reminder"
            );
        }

        if (!Objects.equals(
                payload.path("content").asText(null),
                dto.getContenu())) {

            throw new AccessDeniedException(
                    "Email content does not match the approved reminder"
            );
        }

        JsonNode recipients = payload.path("approvedRecipients");

        if (!recipients.isArray() || recipients.isEmpty()) {
            throw new AccessDeniedException(
                    "Approved reminder recipients are missing"
            );
        }

        boolean approvedRecipient = false;

        for (JsonNode recipient : recipients) {

            JsonNode approvedMemberId =
                    recipient.path("memberId");

            String approvedEmail =
                    recipient.path("email").asText(null);

            if (approvedMemberId.isIntegralNumber()
                    && approvedMemberId.canConvertToLong()
                    && approvedMemberId.asLong() == memberId
                    && Objects.equals(
                    approvedEmail,
                    dto.getDestinataire()
            )) {

                approvedRecipient = true;
                break;
            }
        }

        if (!approvedRecipient) {
            throw new AccessDeniedException(
                    "Email recipient was not approved"
            );
        }
    }

    private void validateReminderMember(
            Long associationId,
            Long memberId,
            String email) {

        MemberDto member =
                memberService.getMemberById(memberId);

        if (member == null
                || !Objects.equals(
                member.getAssociationId(),
                associationId
        )) {

            throw new AccessDeniedException(
                    "Member does not belong to the authorized association"
            );
        }

        if (!Boolean.TRUE.equals(member.getActive())) {
            throw new AccessDeniedException(
                    "Reminder recipient is no longer active"
            );
        }

        if (member.getEmail() == null
                || !Objects.equals(
                member.getEmail().trim(),
                email
        )) {

            throw new AccessDeniedException(
                    "Reminder recipient email has changed"
            );
        }
    }

    private EmailEnvoyeEntity prepareEmailEntity(
            EmailEnvoyeDto dto,
            AssociationEntity association) {

        EmailEnvoyeEntity entity =
                emailEnvoyeMapper.toEntity(dto);

        entity.setId(null);
        entity.setDateEnvoi(null);
        entity.setAssociation(association);
        entity.setStatutEnvoi(null);

        return entity;
    }

    @Override
    public EmailEnvoyeDto sendContactEmail(
            EmailEnvoyeDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Email data is required"
            );
        }

        ValidationUtils.validateEmail(dto.getDestinataire());

        String formattedSubject =
                "[Contact Site] " + dto.getSujet();

        String formattedContent =
                "Message from: " + dto.getNomExpediteur()
                        + " <" + dto.getDestinataire() + ">\n\n"
                        + dto.getContenu();

        String statut = sendEmailViaBrevo(
                destinataireContact,
                formattedSubject,
                formattedContent
        );

        EmailEnvoyeEntity entity =
                EmailEnvoyeEntity.builder()
                        .nomExpediteur(dto.getNomExpediteur())
                        .destinataire(destinataireContact)
                        .sujet(formattedSubject)
                        .contenu(formattedContent)
                        .statutEnvoi(statut)
                        .build();

        EmailEnvoyeEntity saved =
                emailEnvoyeRepository.save(entity);

        log.info(
                "sendContactEmail completed - id: {}, status: {}",
                saved.getId(),
                statut
        );

        return emailEnvoyeMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmailEnvoyeDto getEmailById(Long id) {

        EmailEnvoyeEntity entity = getEmailOrThrow(id);

        checkEmailAccess(entity);

        log.info("getEmailById ok - id: {}", id);

        return emailEnvoyeMapper.toDto(entity);
    }

    @Override
    public void deleteEmail(Long id) {

        EmailEnvoyeEntity entity = getEmailOrThrow(id);

        checkEmailAccess(entity);

        emailEnvoyeRepository.delete(entity);

        log.info("deleteEmail ok - id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmailEnvoyeDto> getEmailsByFilters(
            EmailEnvoyeFilter filter,
            Pageable pageable) {

        EmailEnvoyeFilter effectiveFilter =
                filter == null
                        ? new EmailEnvoyeFilter()
                        : filter.toBuilder().build();

        if (!securityUtils.isSuperAdmin()) {

            if (!securityUtils.isAdmin()) {
                throw new AccessDeniedException(
                        "Administrative access is required"
                );
            }

            Long associationId =
                    effectiveFilter.getAssociationId();

            if (associationId != null) {

                securityUtils.checkAssociationAdminAccess(
                        associationId
                );

                effectiveFilter.setAssociationIds(
                        Set.of(associationId)
                );

            } else {

                Set<Long> authorizedAssociationIds =
                        getAuthorizedAssociationIds();

                if (authorizedAssociationIds.isEmpty()) {
                    return Page.empty(pageable);
                }

                effectiveFilter.setAssociationIds(
                        authorizedAssociationIds
                );
            }
        }

        Page<EmailEnvoyeDto> result =
                emailEnvoyeRepository
                        .findAllByFilters(
                                effectiveFilter,
                                pageable
                        )
                        .map(emailEnvoyeMapper::toDto);

        log.info(
                "getEmailsByFilters ok - total: {}",
                result.getTotalElements()
        );

        return result;
    }

    private Set<Long> getAuthorizedAssociationIds() {

        return securityUtils.getCurrentUser()
                .getUserAssociationRoles()
                .stream()
                .filter(Objects::nonNull)
                .filter(role -> role.getAssociation() != null)
                .map(role -> role.getAssociation().getId())
                .filter(Objects::nonNull)
                .filter(id -> id > 0)
                .distinct()
                .filter(securityUtils::isAssociationAdmin)
                .collect(Collectors.toUnmodifiableSet());
    }

    private String sendEmailViaBrevo(
            String destinataire,
            String sujet,
            String contenu) {

        boolean success =
                brevoEmailService.envoyerEmail(
                        destinataire,
                        sujet,
                        contenu
                );

        return success ? SUCCES : ECHEC;
    }

    private void checkEmailAccess(
            EmailEnvoyeEntity entity) {

        if (securityUtils.isSuperAdmin()) {
            return;
        }

        if (entity.getAssociation() == null) {
            throw new AccessDeniedException(
                    "Access to this email is restricted"
            );
        }

        securityUtils.checkAssociationAdminAccess(
                entity.getAssociation().getId()
        );
    }

    private EmailEnvoyeEntity getEmailOrThrow(Long id) {

        return emailEnvoyeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(EMAIL, id)
                );
    }

    private AssociationEntity getAssociationOrThrow(Long id) {

        return associationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(ASSOCIATION, id)
                );
    }
}
