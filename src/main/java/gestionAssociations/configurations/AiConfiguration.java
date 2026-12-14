package gestionAssociations.configurations;

import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfiguration {

    @Bean("openAiChatClient")
    @ConditionalOnProperty(
            name = "ai.providers.openai.enabled",
            havingValue = "true"
    )
    public ChatClient openAiChatClient(
            OpenAiChatModel openAiChatModel) {

        return ChatClient.builder(openAiChatModel)
                .build();
    }

    @Bean("anthropicChatClient")
    @ConditionalOnProperty(
            name = "ai.providers.anthropic.enabled",
            havingValue = "true"
    )
    public ChatClient anthropicChatClient(
            AnthropicChatModel anthropicChatModel) {

        return ChatClient.builder(anthropicChatModel)
                .build();
    }

    @Bean("groqChatClient")
    @ConditionalOnProperty(
            name = "ai.providers.groq.enabled",
            havingValue = "true"
    )
    public ChatClient groqChatClient(
            @Value("${ai.providers.groq.base-url}") String baseUrl,
            @Value("${ai.providers.groq.api-key}") String apiKey,
            @Value("${ai.providers.groq.model}") String model,
            @Value("${ai.providers.groq.temperature}") double temperature,
            @Value("${ai.providers.groq.max-tokens}") int maxTokens) {

        // Groq uses an OpenAI-compatible API.
        OpenAiApi groqApi = OpenAiApi.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .build();

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(model)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .build();

        OpenAiChatModel groqChatModel = OpenAiChatModel.builder()
                .openAiApi(groqApi)
                .defaultOptions(options)
                .build();

        return ChatClient.builder(groqChatModel)
                .build();
    }
}