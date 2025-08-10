# Guidelines for GitHub Copilot - AI To-Do List Project

Hello Copilot, these are the rules and guidelines for you to generate high-quality and consistent code for our AI-powered To-Do List project. Please adhere strictly to the principles below.

## Core Principles

1.  **API-First Design:** The contract between the frontend and backend is paramount. Before implementing a feature, we first define the API endpoint, its request body, and the expected response structure.
    * *Example prompt for Copilot:* `// Define a DTO for the AI-powered todo list generation request. It should include goal, totalDays, and taskDuration.`

2.  **Clean Architecture & Separation of Concerns:** We maintain a strict separation of layers in both the backend and frontend to ensure the codebase is modular, scalable, and easy to maintain.

3.  **Component-Driven Development (CDD):** The frontend UI is built from the bottom up, starting with small, reusable, and independently testable components.
    * *Example prompt for Copilot:* `// Create a reusable Timer component in React and TypeScript, styled with Tailwind CSS. It should accept 'durationInSeconds' as a prop and have 'start', 'pause', and 'reset' controls.`

---

## Tech Stack

* **Backend:** **Java 17+** with **Spring Boot 3+**, **Spring Data JPA (Hibernate)**, **Spring Security**.
* **Database:** **PostgreSQL**.
* **Frontend:** **React 18+** with **TypeScript**, **Tailwind CSS**, **React Router**, **React Query**.
* **Testing:** **JUnit 5 & Mockito** (Backend), **Jest & React Testing Library** (Frontend).

---

## Detailed Guidelines

### 1. Backend (Java & Spring Boot)

* **Structure:** Strictly follow the `Controller` -> `Service` -> `Repository` architecture.
    * **`@RestController` (Controllers):** Responsible for defining API endpoints. They handle HTTP requests, validate input using DTOs with validation annotations (e.g., `@Valid`), and call `Service` layer methods. **They must not contain any business logic.**
    * **`@Service` (Services):** Contain 100% of the business logic. They orchestrate calls to `Repository` layers and other services. This is where interactions with external APIs (like Gemini) happen.
    * **`@Repository` (Repositories):** Interfaces extending `JpaRepository`. Responsible solely for data access and interaction with the database.
* **Data Transfer Objects (DTOs):** **Always** use DTOs to transfer data between the client and the server. This decouples the API layer from the database entities. Use libraries like MapStruct or manual mapping to convert between Entities and DTOs.
* **JPA Entities (`@Entity`):** These are plain Java objects representing database tables. They should only contain fields and relationships, not business logic.
* **Security:** Use **Spring Security** with **JWT** for stateless authentication. Create a `JwtAuthenticationFilter` to process the token on each request.
* **Testing (JUnit 5 & Mockito):**
    * Use **Mockito** to write unit tests for the `Service` layer, mocking the `Repository` dependencies.
    * Use `@WebMvcTest` to test the `Controller` layer, mocking the `Service` layer.
    * Use `@SpringBootTest` with `Testcontainers` for full integration tests when necessary.

### 2. Frontend (React & TypeScript)

* **Tailwind CSS Mindset:**
    * **DO NOT** write separate `.css` or `.scss` files. Embrace the utility-first approach.
    * Define project-specific design tokens (colors, fonts, spacing) in `tailwind.config.js` under the `theme.extend` key to ensure UI consistency.
* **Reusable Components:**
    * Build a robust library of presentational components (e.g., `Button.tsx`, `Input.tsx`, `Card.tsx`, `Modal.tsx`, `Spinner.tsx`) styled purely with Tailwind.
    * Always prefer creating a new, well-defined component over duplicating JSX and class names.
* **State Management:**
    * **React Query (TanStack Query):** Use for all server state management (fetching, caching, synchronizing, and updating data from the backend). This is the default choice for data fetching.
    * **React Context API:** Use for global UI state that is not server-related (e.g., theme, authentication status).
    * **`useState` / `useReducer`:** Use for simple, local component state.
* **TypeScript:**
    * Define clear types for all component props, state, and especially for API request/response payloads. Create a `types/api.ts` file to store these definitions.
* **Testing (React Testing Library & Jest):**
    * Focus on testing what the user sees and does. Use `getByRole`, `getByText`, and `userEvent` to simulate user interactions.
    * Avoid testing implementation details. Test the component's behavior, not its internal state.
    * Every complex component and custom hook must have its own test file.

### 3. General Conventions

* **Immutability:** Treat state as immutable, especially in the frontend. When updating state, always create a new object or array.
* **Error Handling:** The backend must return meaningful HTTP status codes and a consistent JSON error object (e.g., `{ "timestamp": "...", "status": 400, "error": "Bad Request", "message": "Email is already in use" }`). The frontend must gracefully handle these errors and show user-friendly messages.
* **Code Style:** Use Prettier for the frontend and the standard Google Java Style Guide for the backend to ensure consistent formatting.

Thank you for your cooperation! Let's build an amazing application.