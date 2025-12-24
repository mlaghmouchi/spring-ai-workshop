package com.example.rag.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.azure.AzureOpenAiChatModel;
import dev.langchain4j.model.azure.AzureOpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import jakarta.annotation.PostConstruct;

@Configuration
public class LangChain4jConfig {
    
    @Value("${langsmith.enabled:false}")
    private boolean langSmithEnabled;
    
    @Value("${langsmith.api-key:}")
    private String langSmithApiKey;
    
    @Value("${langsmith.project:rag-kb-explorer}")
    private String langSmithProject;
    
    @PostConstruct
    public void configureLangSmith() {
        if (langSmithEnabled && !langSmithApiKey.isEmpty()) {
            System.setProperty("LANGCHAIN_API_KEY", langSmithApiKey);
            System.setProperty("LANGCHAIN_PROJECT", langSmithProject);
            System.setProperty("LANGCHAIN_TRACING_V2", "true");
            System.out.println("✓ LangSmith tracing enabled for LangChain4j");
        }
    }

    @Value("${qdrant.host:localhost}")
    private String qdrantHost;

    @Value("${qdrant.port:6333}")
    private int qdrantPort;

    @Value("${qdrant.collection-name:rag-documents}")
    private String collectionName;

    @Value("${langchain4j.use-azure-embeddings:true}")
    private boolean useAzureEmbeddings;

    @Value("${azure.openai.endpoint:}")
    private String azureOpenAiEndpoint;

    @Value("${azure.openai.api-key:}")
    private String azureOpenAiApiKey;

    @Value("${azure.openai.deployment-name:o4-mini}")
    private String chatDeploymentName;

    @Value("${azure.openai.embedding-deployment-name:text-embedding-ada-002}")
    private String embeddingDeploymentName;

    @Bean
    @ConditionalOnProperty(name = "rag.vectorstore.type", havingValue = "qdrant")
    public EmbeddingStore<TextSegment> qdrantEmbeddingStore() {
        return QdrantEmbeddingStore.builder()
                .host(qdrantHost)
                .port(qdrantPort)
                .collectionName(collectionName)
                .useTls(false)
                .build();
    }

    @Bean
    public EmbeddingModel langChainEmbeddingModel() {
        if (useAzureEmbeddings && !azureOpenAiEndpoint.isEmpty() && !azureOpenAiApiKey.isEmpty() && !embeddingDeploymentName.isEmpty()) {
            System.out.println("LangChain4j Azure OpenAI Embedding Model configured using deployment: " + embeddingDeploymentName);
            return AzureOpenAiEmbeddingModel.builder()
                    .endpoint(azureOpenAiEndpoint)
                    .apiKey(azureOpenAiApiKey)
                    .deploymentName(embeddingDeploymentName)
                    .build();
        }
        System.out.println("LangChain4j using local AllMiniLmL6V2EmbeddingModel.");
        return new AllMiniLmL6V2EmbeddingModel();
    }

    @Bean
    public ChatModel langChainChatModel() {
        if (!azureOpenAiEndpoint.isEmpty() && !azureOpenAiApiKey.isEmpty() && !chatDeploymentName.isEmpty()) {
            System.out.println("LangChain4j Azure OpenAI Chat Model configured using deployment: " + chatDeploymentName);

            AzureOpenAiChatModel.Builder builder = AzureOpenAiChatModel.builder()
                    .endpoint(azureOpenAiEndpoint)
                    .apiKey(azureOpenAiApiKey)
                    .deploymentName(chatDeploymentName)
                    .maxCompletionTokens(2000);

            if (chatDeploymentName.contains("o4") || chatDeploymentName.contains("gpt-4o")) {
                builder.temperature(1.0);
            } else {
                builder.temperature(0.7);
            }

            return builder.build();
        }
        throw new IllegalStateException("Azure OpenAI chat model configuration (endpoint, api-key, chat-deployment-name) is required but incomplete.");
    }
}