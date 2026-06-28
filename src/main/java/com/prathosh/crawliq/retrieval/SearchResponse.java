package com.prathosh.crawliq.retrieval;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SearchResponse {
    private List<SearchMatch> matches;
}
