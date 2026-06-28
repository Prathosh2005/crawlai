package com.prathosh.crawliq.retrieval;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SearchRequest {
    @NotBlank(message = "Question cannot be blank")
    private String question;
}
