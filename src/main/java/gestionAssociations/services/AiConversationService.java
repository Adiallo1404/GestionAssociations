package gestionAssociations.services;

import gestionAssociations.dto.AiConversationDto;
import gestionAssociations.dto.filter.AiConversationFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AiConversationService {

    /**
     * Creates a conversation for the authenticated user
     * within the specified association.
     *
     * @param associationId the association ID
     * @param title the conversation title
     * @return the created conversation
     */
    AiConversationDto createConversation(Long associationId, String title);

    /**
     * Retrieves a conversation owned by the authenticated user.
     *
     * @param associationId the association ID
     * @param conversationId the conversation ID
     * @return the requested conversation
     */
    AiConversationDto getConversationById(Long associationId, Long conversationId);

    /**
     * Returns a paginated list of conversations owned by
     * the authenticated user and matching the given filters.
     *
     * @param associationId the association ID
     * @param filter the filter criteria
     * @param pageable pagination and sorting information
     * @return a page of matching conversations
     */
    Page<AiConversationDto> getConversationsByFilters(
            Long associationId,
            AiConversationFilter filter,
            Pageable pageable
    );

    /**
     * Updates the title of an existing conversation.
     *
     * @param associationId the association ID
     * @param conversationId the conversation ID
     * @param title the new conversation title
     * @return the updated conversation
     */
    AiConversationDto renameConversation(
            Long associationId,
            Long conversationId,
            String title
    );

    /**
     * Archives an existing conversation.
     *
     * @param associationId the association ID
     * @param conversationId the conversation ID
     * @return the archived conversation
     */
    AiConversationDto archiveConversation(Long associationId, Long conversationId);

    /**
     * Restores an archived conversation.
     *
     * @param associationId the association ID
     * @param conversationId the conversation ID
     * @return the restored conversation
     */
    AiConversationDto restoreConversation(Long associationId, Long conversationId);

    /**
     * Updates the conversation's last activity timestamp.
     *
     * @param associationId the association ID
     * @param conversationId the conversation ID
     */
    void touchConversation(Long associationId, Long conversationId);
}