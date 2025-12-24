package com.example.rag.config;

import com.azure.ai.openai.OpenAIClient;
import com.azure.ai.openai.OpenAIClientBuilder;
import com.azure.core.credential.AzureKeyCredential;
import org.springframework.ai.azure.openai.AzureOpenAiEmbeddingModel;
import org.springframework.ai.azure.openai.AzureOpenAiEmbeddingOptions;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class VectorStoreConfig {
    
    @Value("${rag.vectorstore.type:pgvector}")
    private String vectorStoreType;

    @Value("${azure.openai.endpoint:}")
    private String azureEndpoint;

    @Value("${azure.openai.api-key:}")
    private String apiKey;

    @Value("${azure.openai.deployment-name:gpt-4}")
    private String deploymentName;

    @Value("${azure.openai.embedding-deployment-name:text-embedding-ada-002}")
    private String embeddingDeploymentName;

    @Bean
    public EmbeddingModel embeddingModel() {
        OpenAIClient openAIClient = new OpenAIClientBuilder()
                .endpoint(azureEndpoint)
                .credential(new AzureKeyCredential(apiKey))
                .buildClient();

        return new AzureOpenAiEmbeddingModel(
                openAIClient,
                MetadataMode.EMBED,
                AzureOpenAiEmbeddingOptions.builder()
                        .deploymentName(embeddingDeploymentName)
                        .build()
        );
    }

    @Bean
    @Primary
    @ConditionalOnProperty(name = "rag.vectorstore.type", havingValue = "pgvector", matchIfMissing = true)
    public VectorStore vectorStore(
            JdbcTemplate jdbcTemplate,
            EmbeddingModel embeddingModel) {
        return PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
                .removeExistingVectorStoreTable(false)
                .indexType(PgVectorStore.PgIndexType.HNSW)
                .build();
    }
}

