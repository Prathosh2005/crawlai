package com.prathosh.crawliq.rag;

import com.prathosh.crawliq.embedding.EmbeddingService;
import com.prathosh.crawliq.retrieval.SearchMatch;
import com.prathosh.crawliq.retrieval.VectorStoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpMethod;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RagService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;
    private final RestTemplate restTemplate;

    public RagService(EmbeddingService embeddingService, VectorStoreService vectorStoreService) {
        this.embeddingService = embeddingService;
        this.vectorStoreService = vectorStoreService;
        this.restTemplate = new RestTemplate();
    }

    public RagResponse generateAnswer(RagRequest request) {
        String question = request.getQuestion();
        
        // 1. Generate an embedding for the user's question
        float[] queryEmbedding = embeddingService.embedQuery(question);

        // 2. Retrieve the Top 5 most relevant chunks
        List<SearchMatch> topMatches = vectorStoreService.search(queryEmbedding, 5);

        // 3. Combine those chunks into a context string
        String context = topMatches.stream()
                .map(SearchMatch::getContent)
                .collect(Collectors.joining("\n\n"));

        // Extract unique source URLs
        List<String> sources = topMatches.stream()
                .map(SearchMatch::getSourceUrl)
                .distinct()
                .collect(Collectors.toList());

        // 4. Build a prompt
        String prompt = "You are a helpful assistant. Answer the user's question ONLY using the provided context.\n" +
                "If the answer is not contained in the context, reply exactly with: \"I could not find the answer in the crawled website.\"\n\n" +
                "Context:\n" + context + "\n\n" +
                "Question: " + question;

        // 5. Call Gemini Generative Language API
        log.info("Prompt length: {}", prompt.length());
        log.info("Number of retrieved chunks: {}", topMatches.size());
        log.info("Total context length: {}", context.length());
        if (prompt.length() > 10000) {
            log.warn("Prompt length exceeds 10,000 characters!");
        }
        
        String answer = callGeminiApi(prompt);

        // 6. Return response
        return RagResponse.builder()
                .question(question)
                .answer(answer)
                .sources(sources)
                .build();
    }

    @SuppressWarnings("unchecked")
    private String callGeminiApi(String prompt) {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                )
        );

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        
        try {
            Map<String, Object> response = restTemplate.postForObject(url, entity, Map.class);
            
            if (response != null && response.containsKey("candidates")) {
                List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
                if (!candidates.isEmpty()) {
                    Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                    if (content != null && content.containsKey("parts")) {
                        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                        if (!parts.isEmpty()) {
                            return (String) parts.get(0).get("text");
                        }
                    }
                }
            }
            return "I could not generate an answer.";
        } catch (RestClientResponseException e) {
            log.error("========== GEMINI ERROR ==========");
            log.error("Status Code: {}", e.getStatusCode().value());
            log.error("Status: {}", e.getStatusCode());
            log.error("Response Body: {}", e.getResponseBodyAsString());
            log.error("Prompt Length: {}", prompt.length());
            log.error("Request URL: {}", url.substring(0, url.indexOf("?")));
            log.error("Model Name: gemini-2.5-flash");
            
            if (e.getStatusCode().value() == 404) {
                try {
                    log.info("Fetching available models to help debug...");
                    String modelsUrl = "https://generativelanguage.googleapis.com/v1beta/models?key=" + apiKey;
                    ResponseEntity<String> modelsResponse = restTemplate.exchange(modelsUrl, HttpMethod.GET, null, String.class);
                    log.info("AVAILABLE MODELS:\n{}", modelsResponse.getBody());
                } catch (Exception ex) {
                    log.error("Failed to fetch available models", ex);
                }
            }
            
            throw new RuntimeException("Failed to generate answer from Gemini API", e);
        }
        catch (Exception e) {
            log.error("Unexpected exception", e);
            throw e;
        }
    }
}
