# Architecture

CrawlIQ uses a Retrieval-Augmented Generation (RAG) architecture to provide intelligent answers based on website content.

## Workflow

The system follows this primary flow:

**User -> Spring Boot -> Web Crawler -> Chunking -> Embeddings -> Vector Database -> Gemini -> Response**

1. **User**: Sends a query along with a target URL or relies on pre-crawled data.
2. **Spring Boot**: The core application that orchestrates the flow and handles API requests.
3. **Web Crawler**: Navigates the target website and extracts raw text content.
4. **Chunking**: Breaks down the extracted text into manageable, semantically meaningful segments (chunks).
5. **Embeddings**: Converts the text chunks into vector representations (embeddings) suitable for semantic search.
6. **Vector Database**: Stores the generated embeddings and enables fast similarity search against user queries.
7. **Gemini**: The Large Language Model that takes the user query and the retrieved relevant context from the Vector DB to generate a cohesive answer.
8. **Response**: The final generated answer returned to the User.
