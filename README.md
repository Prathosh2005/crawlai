# CrawlIQ

## Overview

CrawlIQ is a Retrieval-Augmented Generation (RAG) chatbot that can crawl any website, convert its content into embeddings using Google's Gemini Embedding API, perform semantic search using cosine similarity, and answer user questions grounded in the crawled website.

## Features

* Recursive website crawling
* HTML text extraction
* Intelligent text chunking
* Gemini Embedding API integration
* In-memory vector database
* Cosine similarity semantic search
* RAG-based answer generation
* Simple web interface

## Tech Stack

* Java 21
* Spring Boot
* Maven
* Jsoup
* Gemini API
* HTML
* CSS
* JavaScript

## Project Architecture

User URL
→ Recursive Web Crawler
→ Text Extraction
→ Chunking
→ Gemini Embeddings
→ In-Memory Vector Store
→ Semantic Search
→ Gemini Answer Generation

## Setup

1. Clone the repository.
2. Create a `.env` file containing your Gemini API key.
3. Run the Spring Boot application.
4. Open `http://localhost:8080`.

## API Endpoints

POST `/api/embed`

Indexes a website.

POST `/api/search`

Performs semantic search.

POST `/api/chat`

Generates answers using Retrieval-Augmented Generation.

## Future Improvements

* Persistent vector database
* Multi-user support
* Streaming AI responses
* PDF document ingestion

## Author

Prathosh Thangaraj
