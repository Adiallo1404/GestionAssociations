package gestionAssociations.services.impl;

import gestionAssociations.dto.AiConversationDto;
import gestionAssociations.dto.filter.AiConversationFilter;
import gestionAssociations.entity.AiConversationEntity;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.enums.AiConversationStatus;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.AiConversationMapper;
import gestionAssociations.repository.AiConversationRepository;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.AiConversationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AiConversationServiceImpl implements AiConversationService {

    static final String CONVERSATION = "AI Conversation";
    static final String ASSOCIATION = "Association";
    static final String DEFAULT_TITLE = "New conversation";
    static final int MAX_TITLE_LENGTH = 255;
    static final int MAX_PAGE_SIZE = 100;

    AiConversationRepository aiConversationRepository;
    AssociationRepository associationRepository;
    AiConversationMapper aiConversationMapper;
    SecurityUtils securityUtils;

    @Override
    public AiConversationDto createConversation(Long associationId, String title) {

        UserEntity currentUser = securityUtils.getCurrentUser();

        checkAssociationAccess(associationId, currentUser.getId());

        AssociationEntity association = associationRepository.findById(associationId)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, associationId));

        AiConversationEntity conversation = new AiConversationEntity();

        conversation.setTitle(normalizeTitle(title, true));
        conversation.setUser(currentUser);
        conversation.setAssociation(association);
        conversation.setStatus(AiConversationStatus.ACTIVE);

        AiConversationEntity saved = aiConversationRepository.saveAndFlush(conversation);

        log.info("createConversation end ok - id: {}, associationId: {}, userId: {}",
                saved.getId(), associationId, currentUser.getId());

        return aiConversationMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AiConversationDto getConversationById(Long associationId, Long conversationId) {

        AiConversationEntity conversation = findOwnedConversation(associationId, conversationId);

        log.info("getConversationById end ok - id: {}", conversationId);

        return aiConversationMapper.toDto(conversation);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AiConversationDto> getConversationsByFilters(
            Long associationId,
            AiConversationFilter filter,
            Pageable pageable) {

        UserEntity currentUser = securityUtils.getCurrentUser();

        checkAssociationAccess(associationId, currentUser.getId());

        AiConversationFilter effectiveFilter =
                filter != null ? filter : new AiConversationFilter();

        Pageable effectivePageable = normalizePageable(pageable);

        Page<AiConversationDto> result = aiConversationRepository
                .findAllByFilters(
                        effectiveFilter,
                        currentUser.getId(),
                        associationId,
                        effectivePageable
                )
                .map(aiConversationMapper::toDto);

        log.info("getConversationsByFilters end ok - associationId: {}, userId: {}, total: {}",
                associationId, currentUser.getId(), result.getTotalElements());

        return result;
    }

    @Override
    public AiConversationDto renameConversation(
            Long associationId,
            Long conversationId,
            String title) {

        AiConversationEntity conversation = findOwnedConversation(associationId, conversationId);

        conversation.setTitle(normalizeTitle(title, false));

        AiConversationEntity updated = aiConversationRepository.saveAndFlush(conversation);

        log.info("renameConversation end ok - id: {}", conversationId);

        return aiConversationMapper.toDto(updated);
    }

    @Override
    public AiConversationDto archiveConversation(Long associationId, Long conversationId) {

        AiConversationEntity conversation = findOwnedConversation(associationId, conversationId);

        if (conversation.getStatus() == AiConversationStatus.ARCHIVED) {
            return aiConversationMapper.toDto(conversation);
        }

        conversation.setStatus(AiConversationStatus.ARCHIVED);

        AiConversationEntity updated = aiConversationRepository.saveAndFlush(conversation);

        log.info("archiveConversation end ok - id: {}", conversationId);

        return aiConversationMapper.toDto(updated);
    }

    @Override
    public AiConversationDto restoreConversation(Long associationId, Long conversationId) {

        AiConversationEntity conversation = findOwnedConversation(associationId, conversationId);

        if (conversation.getStatus() == AiConversationStatus.ACTIVE) {
            return aiConversationMapper.toDto(conversation);
        }

        conversation.setStatus(AiConversationStatus.ACTIVE);

        AiConversationEntity updated = aiConversationRepository.saveAndFlush(conversation);

        log.info("restoreConversation end ok - id: {}", conversationId);

        return aiConversationMapper.toDto(updated);
    }

    @Override
    public void touchConversation(Long associationId, Long conversationId) {

        AiConversationEntity conversation = findOwnedConversation(associationId, conversationId);

        conversation.setUpdatedAt(LocalDateTime.now());

        aiConversationRepository.save(conversation);

        log.debug("touchConversation end ok - id: {}", conversationId);
    }

    // Private helpers

    private AiConversationEntity findOwnedConversation(
            Long associationId,
            Long conversationId) {

        UserEntity currentUser = securityUtils.getCurrentUser();

        checkAssociationAccess(associationId, currentUser.getId());

        return aiConversationRepository
                .findByIdAndUserIdAndAssociationId(
                        conversationId,
                        currentUser.getId(),
                        associationId
                )
                .orElseThrow(() -> new ResourceNotFoundException(CONVERSATION, conversationId));
    }

    private void checkAssociationAccess(Long associationId, Long userId) {

        if (securityUtils.isSuperAdmin()) {
            return;
        }

        if (!associationRepository.existsByIdAndUserAssociationRolesUserId(
                associationId, userId)) {

            throw new AccessDeniedException(
                    "Access denied: you do not belong to this association"
            );
        }
    }

    private String normalizeTitle(String title, boolean allowDefault) {

        if (title == null || title.isBlank()) {

            if (allowDefault) {
                return DEFAULT_TITLE;
            }

            throw new IllegalArgumentException("Conversation title is required");
        }

        String normalizedTitle = title.strip();

        if (normalizedTitle.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException(
                    "Conversation title must not exceed 255 characters"
            );
        }

        return normalizedTitle;
    }

    private Pageable normalizePageable(Pageable pageable) {

        Sort sort = Sort.by(
                Sort.Order.desc("updatedAt"),
                Sort.Order.desc("id")
        );

        if (pageable == null || pageable.isUnpaged()) {
            return PageRequest.of(0, 20, sort);
        }

        return PageRequest.of(
                pageable.getPageNumber(),
                Math.min(pageable.getPageSize(), MAX_PAGE_SIZE),
                sort
        );
    }
}