<<<<<<< HEAD
# crawliq
CrawlIQ - A RAG-Powered Website Intelligence Assistant that recursively crawls websites and answers questions using Retrieval-Augmented Generation.
=======
# CrawlIQ

## Project Overview
CrawlIQ is a RAG-powered website intelligence assistant built for the ClaySys AI Hackathon. It enables users to extract meaningful insights and answers from websites by leveraging intelligent web crawling, advanced document processing, and the power of Gemini's LLM.

## Problem Statement
Traditional keyword-based search on websites often fails to provide direct, context-aware answers to user queries. Users waste time sifting through multiple pages to find the exact information they need.

## Proposed Solution
CrawlIQ solves this by combining web crawling with Retrieval-Augmented Generation (RAG). By scraping website content, generating vector embeddings, and utilizing the Gemini LLM, CrawlIQ provides accurate, context-aware, and natural language responses directly related to the website's content.

## High-Level Architecture
- **Framework**: Spring Boot
- **Web Crawler**: Custom crawler to extract text from target URLs
- **Processing**: Content chunking and vector embeddings generation
- **Vector Database**: For storing and retrieving embeddings
- **LLM**: Gemini for generating intelligent responses
- **Flow**: User -> Spring Boot -> Web Crawler -> Chunking -> Embeddings -> Vector Database -> Gemini -> Response

## Technology Stack
- Java 21 / Spring Boot 3.x
- Web Crawling Library
- Vector Database
- Google Gemini API

## Planned Features
- URL-based website crawling
- Intelligent text chunking and vectorization
- Natural language query interface
- Source citation for generated answers

## Development Roadmap
- **Phase 1**: Project Setup & Architecture Design (Current)
- **Phase 2**: Web Crawler Implementation & Content Chunking
- **Phase 3**: Vector Database Integration & Embeddings
- **Phase 4**: Gemini API Integration & RAG Pipeline
- **Phase 5**: UI/UX Development & Polish

## Setup Instructions
*(Placeholder: Setup instructions will be provided as development progresses)*
>>>>>>> master
