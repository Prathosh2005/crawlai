package com.prathosh.crawliq.rag;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RagResponse {
    private String question;
    private String answer;
    private List<String> sources;
}
