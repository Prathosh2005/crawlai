package com.prathosh.crawliq.embedding;

import com.prathosh.crawliq.chunking.DocumentChunk;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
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

    @PostConstruct
    public void validateConfiguration() {
        log.info("--- TEMPORARY STARTUP LOG ---");
        log.info("GEMINI_API_KEY Environment Variable Exists: {}", System.getenv("GEMINI_API_KEY") != null);
        log.info("Injected apiKey field exists: {}", apiKey != null && !apiKey.isBlank());
        log.info("Injected apiKey length: {}", apiKey != null ? apiKey.length() : 0);
        log.info("-----------------------------");

        if (apiKey == null || apiKey.isBlank() || apiKey.equals("YOUR_API_KEY")) {
            System.err.println("==================================================");
            System.err.println("CrawlIQ AI Configuration");
            System.err.println("ERROR: GEMINI_API_KEY is not configured.");
            System.err.println("Application cannot start without a valid API key.");
            System.err.println("==================================================");
            throw new IllegalStateException("GEMINI_API_KEY is not configured. Application cannot start.");
        }
        
        System.out.println("==================================================");
        System.out.println("CrawlIQ AI Configuration");
        System.out.println("Gemini API Key: Loaded \u2713");
        System.out.println("Embedding Model: gemini-embedding-2");
        System.out.println("Expected Vector Dimension: 3072");
        System.out.println("==================================================");
    }

    public List<EmbeddingResult> embedChunks(List<DocumentChunk> chunks) {
        List<EmbeddingResult> results = new ArrayList<>();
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

                    float[] floatValues = new float[values.size()];
                    for (int i = 0; i < values.size(); i++) {
                        floatValues[i] = values.get(i).floatValue();
                    }

                    results.add(EmbeddingResult.builder()
                            .chunkId(chunk.getChunkId())
                            .sourceUrl(chunk.getSourceUrl())
                            .vectorDimension(values != null ? values.size() : 0)
                            .vector(floatValues)
                            .build());
                } else {
                    log.error("Failed to extract embedding from response: {}", response);
                    throw new RuntimeException("Failed to extract embedding from response.");
                }
            } catch (RestClientResponseException e) {
                log.error("Gemini API Error. Status Code: {}", e.getStatusCode());
                log.error("Response Body: {}", e.getResponseBodyAsString());
                throw new RuntimeException("Gemini API call failed with status " + e.getStatusCode(), e);
            } catch (Exception e) {
                log.error("Error calling Gemini API for chunk: {}", chunk.getChunkId(), e);
                throw new RuntimeException("Unexpected error calling Gemini API", e);
            }
        }

        return results;
    }

    public float[] embedQuery(String query) {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-embedding-2:embedContent?key=" + apiKey;

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> requestBody = Map.of(
                    "model", "models/gemini-embedding-2",
                    "content", Map.of(
                            "parts", List.of(
                                    Map.of("text", query)
                            )
                    )
            );

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            Map<String, Object> response = restTemplate.postForObject(url, request, Map.class);

            if (response != null && response.containsKey("embedding")) {
                Map<String, Object> embeddingNode = (Map<String, Object>) response.get("embedding");
                List<Double> values = (List<Double>) embeddingNode.get("values");

                if (values != null && !values.isEmpty()) {
                    float[] floatValues = new float[values.size()];
                    for (int i = 0; i < values.size(); i++) {
                        floatValues[i] = values.get(i).floatValue();
                    }
                    int printLimit = Math.min(5, floatValues.length);
                    List<Float> first5 = new ArrayList<>();
                    for(int i=0; i<printLimit; i++) first5.add(floatValues[i]);
                    log.info("Query vector dimension: {}", floatValues.length);
                    log.info("Query first 5 values: {}", first5);
                    return floatValues;
                }
            }
            throw new RuntimeException("Failed to extract embedding from response.");
        } catch (RestClientResponseException e) {
            log.error("Gemini API Error for query. Status Code: {}", e.getStatusCode());
            log.error("Response Body: {}", e.getResponseBodyAsString());
            throw new RuntimeException("Gemini API call failed for query with status " + e.getStatusCode(), e);
        } catch (Exception e) {
            log.error("Error calling Gemini API for query: {}", query, e);
            throw new RuntimeException("Unexpected error calling Gemini API for query", e);
        }
    }
}
