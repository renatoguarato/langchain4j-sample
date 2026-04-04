package com.example.generativechat.rag;

import com.example.generativechat.config.AiProperties;
import com.example.generativechat.exception.AiIntegrationException;
import java.util.List;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OllamaEmbeddingClient implements EmbeddingClient {

    private final RestClient restClient;
    private final AiProperties aiProperties;

    public OllamaEmbeddingClient(AiProperties aiProperties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        int timeout = Math.toIntExact(aiProperties.getEmbedding().getTimeout().toMillis());
        requestFactory.setConnectTimeout(timeout);
        requestFactory.setReadTimeout(timeout);
        this.restClient = RestClient.builder()
                .baseUrl(aiProperties.getEmbedding().getBaseUrl())
                .requestFactory(requestFactory)
                .build();
        this.aiProperties = aiProperties;
    }

    @Override
    public List<Float> embed(String text) {
        try {
            EmbedResponse response = restClient.post()
                    .uri("/api/embed")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new EmbedRequest(aiProperties.getEmbedding().getModel(), text))
                    .retrieve()
                    .body(EmbedResponse.class);

            if (response == null || response.embeddings() == null || response.embeddings().isEmpty()) {
                throw new AiIntegrationException("O servico de embeddings retornou uma resposta vazia.");
            }

            List<Float> embedding = response.embeddings().getFirst();
            Integer dimensions = aiProperties.getEmbedding().getDimensions();
            if (embedding.size() != dimensions) {
                throw new AiIntegrationException("Dimensao de embedding invalida. Esperado: "
                        + dimensions + ", recebido: " + embedding.size());
            }
            return embedding;
        } catch (AiIntegrationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AiIntegrationException("Falha ao gerar embeddings no runtime configurado.", ex);
        }
    }

    private record EmbedRequest(
            String model,
            String input
    ) {
    }

    private record EmbedResponse(
            List<List<Float>> embeddings
    ) {
    }
}
