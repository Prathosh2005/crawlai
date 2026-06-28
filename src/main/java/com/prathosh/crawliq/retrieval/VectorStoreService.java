package com.prathosh.crawliq.retrieval;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@Service
@Slf4j
public class VectorStoreService {

    private final List<StoredEmbedding> database = new CopyOnWriteArrayList<>();

    public void store(List<StoredEmbedding> embeddings) {
        database.addAll(embeddings);
        log.info("[Instance: {}] Stored {} embeddings. Total in memory: {}", 
                System.identityHashCode(this), embeddings.size(), database.size());
    }

    public List<SearchMatch> search(float[] queryVector, int topK) {
        log.info("[Instance: {}] Starting search. Total embeddings in memory: {}", 
                System.identityHashCode(this), database.size());
        log.info("Query vector dimension: {}", queryVector != null ? queryVector.length : 0);

        if (database.isEmpty()) {
            return new ArrayList<>();
        }

        log.info("First stored embedding dimension: {}", 
                database.get(0).getEmbedding() != null ? database.get(0).getEmbedding().length : 0);

        return database.stream()
                .map(stored -> {
                    double score = cosineSimilarity(queryVector, stored.getEmbedding());
                    log.info("Cosine similarity executed for chunk {}. Score: {}", stored.getChunkId(), score);
                    return SearchMatch.builder()
                            .score(score)
                            .sourceUrl(stored.getSourceUrl())
                            .content(stored.getContent())
                            .build();
                })
                .sorted(Comparator.comparingDouble(SearchMatch::getScore).reversed())
                .limit(topK)
                .collect(Collectors.toList());
    }

    private double cosineSimilarity(float[] vectorA, float[] vectorB) {
        if (vectorA == null || vectorB == null) {
            log.info("Cosine similarity: One of the vectors is null.");
            return 0.0;
        }
        if (vectorA.length == 0 || vectorB.length == 0) {
            log.info("Cosine similarity: One of the vectors has length 0. vectorA.length={}, vectorB.length={}", vectorA.length, vectorB.length);
            return 0.0;
        }
        if (vectorA.length != vectorB.length) {
            log.info("Cosine similarity: Dimension mismatch. vectorA.length={}, vectorB.length={}", vectorA.length, vectorB.length);
            return 0.0;
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += Math.pow(vectorA[i], 2);
            normB += Math.pow(vectorB[i], 2);
        }
        
        if (normA == 0.0 || normB == 0.0) {
            log.info("Cosine similarity: normA or normB is 0.0. dotProduct={}, normA={}, normB={}", dotProduct, normA, normB);
            return 0.0;
        }
        
        double score = dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
        if (score == 0.0) {
            log.info("Cosine similarity: calculated score is 0.0. dotProduct={}, normA={}, normB={}", dotProduct, normA, normB);
        }
        return score;
    }
}
