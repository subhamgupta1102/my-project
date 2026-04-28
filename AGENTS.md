# Project Overview

This is a full-stack application with:

- Backend: Spring Boot (Java)
- Frontend: Angular

# Project Structure

- backend/ -> Spring Boot application
- frontend/ -> Angular application

# Run Instructions

## Backend
- Port: 8080
- Command: mvn spring-boot:run

## Frontend
- Port: 4200
- Command: ng serve

# API Communication

- Frontend calls backend APIs via HTTP (REST)
- Base URL: http://localhost:8080/api

# Important Notes

- CORS must be enabled in backend
- Backend controllers are under: backend/src/main/java
- Angular services handle API calls

# What Codex Should Do

- Understand backend-frontend integration
- Identify API issues
- Fix bugs in API communication
- Suggest improvements in architecture

# Known Issues

- API sometimes fails due to CORS
- Angular environment URL may be incorrect

# Tasks for Codex

- Fix API call issues
- Improve error handling
- Optimize backend services