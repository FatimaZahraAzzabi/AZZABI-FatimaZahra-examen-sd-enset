package ma.enset.transfer.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpServerConfig {

    /** Expose les méthodes @Tool comme outils du serveur MCP (endpoint /mcp). */
    @Bean
    ToolCallbackProvider transferToolCallbacks(TransferTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
