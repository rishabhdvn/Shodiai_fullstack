# Shodh AI Coding Contest Platform

A lightweight, real-time coding contest platform for Shodh AI's Education Platform.

## Overview

This application provides a complete solution for hosting real-time coding contests where students can join using a contest ID, solve programming problems, and see their rankings on a live leaderboard.

### Key Features

- **Contest Management**: Create and manage coding contests with multiple problems
- **Secure Code Execution**: Run user-submitted code inside isolated Docker containers
- **Real-time Leaderboard**: Live updating rankings showing participants' scores
- **Multiple Language Support**: Support for Java, Python, JavaScript, and C++
- **Interactive Code Editor**: Built-in Monaco editor for a seamless coding experience
- **Asynchronous Submission Processing**: Queue-based processing for scalability

## Project Structure

The project is structured as a full-stack application with separate backend and frontend components:

- **Backend**: Spring Boot application with REST API and Docker-based code execution engine
- **Frontend**: Next.js application with React and Tailwind CSS
- **Docker**: Configuration for containerized deployment

## Setup Instructions

### Prerequisites

- Docker and Docker Compose
- Java 17 (for local development)
- Node.js 16+ (for local development)

### Running with Docker Compose

The simplest way to run the entire application is using Docker Compose:

1. Clone the repository
   ```bash
   git clone https://github.com/shodhai/codecontest.git
   cd codecontest
   ```

2. Start the application
   ```bash
   docker-compose up -d
   ```

3. Access the application
   - Frontend: http://localhost:3000
   - Backend API: http://localhost:8080/api
   - H2 Database Console: http://localhost:8082

### Local Development

#### Backend

1. Navigate to the backend directory
   ```bash
   cd backend
   ```

2. Build the application
   ```bash
   ./mvnw clean install
   ```

3. Run the application
   ```bash
   ./mvnw spring-boot:run
   ```

#### Frontend

1. Navigate to the frontend directory
   ```bash
   cd frontend
   ```

2. Install dependencies
   ```bash
   npm install
   ```

3. Run the development server
   ```bash
   npm run dev
   ```

## API Design

The backend provides a RESTful API for interacting with the platform:

### Endpoints

1. **GET /api/contests/{contestId}**
   - Fetches contest details.
   - Response includes title, description, start/end time, and a list of problems.

2. **GET /api/contests/{contestId}/leaderboard**
   - Returns the live leaderboard for a specific contest.
   - Includes participant rankings, scores, and problems solved.

3. **POST /api/submissions**
   - Accepts a submission, adds it to a queue for asynchronous processing.
   - Returns a unique submissionId.
   - Request body includes userId, problemId, code, and language.

4. **GET /api/submissions/{submissionId}**
   - Fetches the latest status and result of a specific submission.
   - Response includes status (e.g., "Pending", "Running", "Accepted").

## Design Choices & Justification

### Backend Architecture

The backend follows a layered architecture with clear separation of concerns:

- **Controller Layer**: Handles HTTP requests and responses
- **Service Layer**: Contains business logic for contest management and submission processing
- **Repository Layer**: Data access layer using Spring Data JPA
- **Model Layer**: Domain entities representing the core business objects

This structure provides maintainability and allows for easier testing and future extensions.

### Docker-based Code Execution

We chose to execute user code inside Docker containers for several reasons:

1. **Security**: Isolates potentially malicious code from the host system
2. **Resource Control**: Limits CPU, memory, and execution time
3. **Language Support**: Easily add support for multiple programming languages
4. **Scalability**: Can be scaled horizontally with container orchestration

The container orchestration approach involves:
1. Creating a temporary directory for each submission
2. Writing the code and input files to this directory
3. Mounting this directory into a language-specific Docker container
4. Running the code with strict resource limits
5. Capturing the output and cleaning up resources

### Frontend State Management

For the frontend, we used React's built-in state management with useState and useEffect hooks for:
- User interaction with the code editor
- Polling for submission status updates
- Refreshing the leaderboard

This approach is simpler than introducing additional state management libraries for a relatively small application.

### Docker Orchestration

The Docker Compose setup was designed for simplicity while ensuring:
- Proper service dependency management
- Shared volumes for code execution
- Environment variable configuration
- Network connectivity between services

This allows for easy development, testing, and deployment across environments.

## Challenges and Trade-offs

### Docker Orchestration

**Challenge**: Running Docker inside Docker for code execution
**Solution**: Mount the Docker socket from the host to allow the container to spawn sibling containers
**Trade-off**: Requires additional security considerations for production deployment

### Code Execution Security

**Challenge**: Securing user code execution to prevent attacks
**Solution**: Strict resource limits, network isolation, and ephemeral containers
**Trade-off**: May limit legitimate uses of network resources or longer-running algorithms

### Real-time Updates

**Challenge**: Providing real-time updates without WebSocket complexity
**Solution**: Polling-based approach for submission status and leaderboard updates
**Trade-off**: Increased server load and slight delay in updates compared to WebSocket

## Future Improvements

1. Add WebSocket support for truly real-time updates
2. Implement authentication and authorization
3. Add support for more programming languages
4. Create contest management UI for administrators
5. Improve code execution engine with better error reporting
6. Add test coverage and integration tests
7. Implement more sophisticated plagiarism detection

---

© 2023 Shodh AI Education Platform
