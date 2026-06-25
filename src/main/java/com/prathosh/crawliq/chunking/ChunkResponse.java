package com.prathosh.crawliq.chunking;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChunkResponse {
    private int pagesCrawled;
    private int chunksCreated;
}
