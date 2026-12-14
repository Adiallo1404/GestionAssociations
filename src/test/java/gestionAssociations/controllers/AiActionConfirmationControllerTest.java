package gestionAssociations.controllers;
import gestionAssociations.services.*;
import gestionAssociations.exception.AiActionConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class AiActionConfirmationControllerTest {
    @Test void repeatedDecisionReturnsConflict() throws Exception {
        var chat = mock(AiChatService.class);
        when(chat.processActionDecision(eq(1L), eq(5L), any())).thenThrow(new AiActionConflictException("Confirmation is no longer pending"));
        var mvc = MockMvcBuilders.standaloneSetup(new AiActionConfirmationController(mock(AiActionConfirmationService.class), chat))
                .setControllerAdvice(new GlobalControllerExceptionHandler()).build();
        mvc.perform(post("/v1/associations/1/ai/confirmations/5/decision").contentType("application/json").content("{\"approved\":true}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value(409));
    }
}
