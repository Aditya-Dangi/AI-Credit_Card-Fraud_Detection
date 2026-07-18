# Credit Card Project Interview Questions - Document Update Design

## Objective

Expand `Backend_Interview_Guide_12-15_LPA_Simplified.docx` with 25 interview questions tied to the user's credit-card fraud-detection project. Preserve the guide's current simplified style: plain-English explanations, concise interview answers, realistic examples, short code samples, and memorable takeaways.

## Known Project Context

The implemented backend is a Java 21 and Spring Boot application using PostgreSQL, Spring Data JPA, Spring Security, JWT, BCrypt, validation dependencies, Lombok, cards, users, transactions, credit limits, and two hard-coded suspicious-transaction rules.

The `frontend` directory is empty. Frontend questions will therefore describe a practical planned Angular client that consumes the existing REST API. The document will clearly avoid claiming that the planned frontend is already implemented.

## Scope

Add one new section named `Credit Card Project: Backend + Angular` before DSA Coding Essentials. It will contain exactly 25 questions:

1. Ten backend questions based on the existing code:
   - Architecture and request flow
   - Registration/login and JWT filtering
   - Object-level authorization
   - Card creation and three-card limit
   - Atomic balance updates and concurrent purchases
   - Fraud-rule design and explainable scoring
   - Validation of null, zero, and negative amounts
   - Exception-handler inconsistencies
   - Secrets, CVV, and card-data security
   - Backend testing strategy

2. Eight planned Angular frontend questions:
   - Feature-based Angular structure
   - Login/register forms with Reactive Forms
   - Authentication service and session state
   - Functional HTTP interceptor for JWT
   - Route guards
   - Card dashboard and reusable card components
   - Transaction form and fraud-result presentation
   - Loading, empty, error, and retry states

3. Seven frontend-backend integration questions:
   - API models and DTO contracts
   - CORS configuration
   - Field-validation error mapping
   - Handling 401 and 403 responses
   - Refresh-token strategy
   - Preventing duplicate transaction submissions
   - Deployment configuration and environment URLs

## Question Format

Every question will use the existing guide format:

- Question banner
- Simple answer
- Interview answer
- Easy example tied to the credit-card project
- Short Java, Angular/TypeScript, SQL, or configuration example where useful
- Remember callout

Answers will distinguish current implementation from recommended improvements. They will not invent production traffic, team size, deployments, or features that do not exist.

## Document Changes

- Update the cover question count from 68 to 93.
- Add the new section to the contents table.
- Insert the project section before DSA so project preparation follows general technical concepts.
- Renumber subsequent questions automatically.
- Update the six-week plan to explicitly practice the new project section.
- Preserve the compact reference-guide typography, colors, page geometry, code formatting, headers, footers, and question grouping.

## Quality and Verification

- Generate the DOCX from the existing builder script rather than manually editing Word XML.
- Open the generated file with `python-docx` and confirm questions Q1-Q93 are present exactly once.
- Export through Microsoft Word to PDF and confirm the final page count.
- Render every PDF page to PNG and visually inspect every page for clipping, broken code blocks, awkward splits, or table-width issues.
- Deliver only the final Word file.

## Success Criteria

The updated guide is successful when it contains 93 focused questions, the 25 new questions accurately reflect the current backend and a clearly planned Angular frontend, explanations remain easy to understand, code examples are short and correct, and the complete document passes structural and visual review.
