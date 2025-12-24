package com.example.rag.config;

import com.azure.ai.openai.OpenAIClient;
import com.azure.ai.openai.OpenAIClientBuilder;
import com.azure.core.credential.AzureKeyCredential;
import org.springframework.ai.azure.openai.AzureOpenAiChatModel;
import org.springframework.ai.azure.openai.AzureOpenAiChatOptions;
import org.springframework.ai.azure.openai.AzureOpenAiEmbeddingModel;
import org.springframework.ai.azure.openai.AzureOpenAiEmbeddingOptions;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.DefaultToolCallingManager;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.micrometer.observation.ObservationRegistry;

@Configuration
public class AzureOpenAiConfig {

    @Value("${azure.openai.endpoint:}")
    private String endpoint;

    @Value("${azure.openai.api-key:}")
    private String apiKey;

    @Value("${azure.openai.deployment-name:gpt-4}")
    private String deploymentName;
    
    @Value("${azure.openai.embedding-deployment-name:text-embedding-ada-002}")
    private String embeddingDeploymentName;
    
    @Bean
    public ToolCallingManager toolCallingManager(
            ObjectProvider<ObservationRegistry> observationRegistryProvider) {
        ObservationRegistry registry = observationRegistryProvider.getIfAvailable(() -> ObservationRegistry.NOOP);
        return DefaultToolCallingManager.builder()
                .observationRegistry(registry)
                .build();
    }
    
    @Bean
    public AzureOpenAiChatModel azureOpenAiChatModel(
            ToolCallingManager toolCallingManager,
            ObjectProvider<ObservationRegistry> observationRegistryProvider) {
        if (endpoint.isEmpty() || apiKey.isEmpty()) {
            throw new IllegalStateException("Azure OpenAI endpoint and API key must be configured");
        }
        
        OpenAIClientBuilder clientBuilder = new OpenAIClientBuilder()
            .endpoint(endpoint)
            .credential(new AzureKeyCredential(apiKey));
        
        AzureOpenAiChatOptions.Builder optionsBuilder = AzureOpenAiChatOptions.builder()
            .deploymentName(deploymentName);
        
        if (deploymentName.contains("o4") || deploymentName.contains("gpt-4o")) {
            optionsBuilder.maxCompletionTokens(2000);
        } else {
            optionsBuilder.maxTokens(2000)
                         .temperature(0.7);
        }
        
        AzureOpenAiChatOptions chatOptions = optionsBuilder.build();
        
        ObservationRegistry registry = observationRegistryProvider.getIfAvailable(() -> ObservationRegistry.NOOP);
        
        return new AzureOpenAiChatModel(
            clientBuilder,
            chatOptions,
            toolCallingManager,
            registry
        );
    }
    
    @Bean
    public ChatClient chatClient(AzureOpenAiChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
    
    @Bean
    public AzureOpenAiEmbeddingModel azureOpenAiEmbeddingModel() {
        if (endpoint.isEmpty() || apiKey.isEmpty()) {
            throw new IllegalStateException("Azure OpenAI endpoint and API key must be configured");
        }
        
        OpenAIClient openAIClient = new OpenAIClientBuilder()
            .endpoint(endpoint)
            .credential(new AzureKeyCredential(apiKey))
            .buildClient();
        
        AzureOpenAiEmbeddingOptions embeddingOptions = AzureOpenAiEmbeddingOptions.builder()
            .deploymentName(embeddingDeploymentName)
            .build();
        
        return new AzureOpenAiEmbeddingModel(
            openAIClient,
            MetadataMode.EMBED,
            embeddingOptions
        );
    }
}

