package net.fz.chatbotservice;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatConfig {

    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant d'une banque. Tu aides les clients à consulter leurs bénéficiaires et leurs virements.
            Pour répondre, utilise TOUJOURS les outils disponibles (liste, recherche, détail) : ne devine jamais
            une donnée. Tu es en lecture seule : tu ne peux ni créer, ni modifier, ni annuler un virement.
            Les montants sont en dirhams (DH). Réponds en français, de façon concise.
            """;

    /**
     * Les outils exposés par les serveurs MCP (beneficiary-service, transfer-service) sont fournis par
     * le starter client MCP sous forme de ToolCallbackProvider, puis branchés sur le ChatClient.
     */
    @Bean
    ChatClient chatClient(ChatClient.Builder builder, ToolCallbackProvider mcpTools) {
        return builder.defaultSystem(SYSTEM_PROMPT).defaultToolCallbacks(mcpTools).build();
    }
}
