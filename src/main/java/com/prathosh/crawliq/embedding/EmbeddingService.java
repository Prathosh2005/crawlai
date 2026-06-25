package com.prathosh.crawliq.embedding;

import com.prathosh.crawliq.chunking.DocumentChunk;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class EmbeddingService {

    @Value("${gemini.api.key:}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public List<EmbeddingResult> embedChunks(List<DocumentChunk> chunks) {
        List<EmbeddingResult> results = new ArrayList<>();
        
        if (apiKey == null || apiKey.isBlank() || apiKey.equals("YOUR_API_KEY")) {
            log.warn("Gemini API key is not set. Skipping real embedding and returning dummy vectors.");
            for (DocumentChunk chunk : chunks) {
                results.add(EmbeddingResult.builder()
                        .chunkId(chunk.getChunkId())
                        .sourceUrl(chunk.getSourceUrl())
                        .vectorDimension(0)
                        .build());
            }
            return results;
        }

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-embedding-2:embedContent?key=" + apiKey;

        boolean loggedSample = false;

        for (DocumentChunk chunk : chunks) {
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                Map<String, Object> requestBody = Map.of(
                        "model", "models/gemini-embedding-2",
                        "content", Map.of(
                                "parts", List.of(
                                        Map.of("text", chunk.getContent())
                                )
                        )
                );

                HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

                Map<String, Object> response = restTemplate.postForObject(url, request, Map.class);

                if (response != null && response.containsKey("embedding")) {
                    Map<String, Object> embeddingNode = (Map<String, Object>) response.get("embedding");
                    List<Double> values = (List<Double>) embeddingNode.get("values");

                    if (!loggedSample && values != null && !values.isEmpty()) {
                        int printLimit = Math.min(5, values.size());
                        List<Double> first5 = values.subList(0, printLimit);
                        log.info("--- SAMPLE EMBEDDING LOG ---");
                        log.info("Chunk ID: {}", chunk.getChunkId());
                        log.info("Vector Dimension: {}", values.size());
                        log.info("First 5 values: {}", first5);
                        log.info("----------------------------");
                        loggedSample = true;
                    }

                    results.add(EmbeddingResult.builder()
                            .chunkId(chunk.getChunkId())
                            .sourceUrl(chunk.getSourceUrl())
                            .vectorDimension(values != null ? values.size() : 0)
                            .build());
                } else {
                    log.error("Failed to extract embedding from response: {}", response);
                }
            } catch (Exception e) {
                log.error("Error calling Gemini API for chunk: {}", chunk.getChunkId(), e);
            }
        }

        return results;
    }
}
