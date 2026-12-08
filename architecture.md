# EasyGuide — Architecture

## 1. Purpose

This document describes the initial software architecture of EasyGuide.

EasyGuide is a mobile-first web application for creating, organizing, sharing, and reading simple visual step-by-step guides.

The architecture should remain simple enough for the MVP while maintaining clear separation between responsibilities.

---

# 2. High-Level Architecture

EasyGuide will use a client-server architecture.

```text
Phone / Computer
       │
       ▼
React Frontend
       │
       │ HTTP / REST API
       ▼
Spring Boot Backend
       │
       ├──────────────→ PostgreSQL
       │
       └──────────────→ Image Storage
```

The application consists of four main parts:

1. Frontend
2. Backend
3. Database
4. Image Storage

---

# 3. Frontend

## Technology

**React**

The frontend is the part of EasyGuide that the user sees and interacts with.

It will be responsible for screens such as:

- Registration and login
- User library
- Managed profile library
- Folder view
- Guide creation
- Guide editing
- Step creation and ordering
- Image upload
- Guide reading
- Public shared guide reading

## Mobile-First

EasyGuide will be designed **mobile-first**.

This is especially important because guide creators should be able to create a guide comfortably from their phone.

For example:

```text
Create Guide
    ↓
Add Step
    ↓
Take / Upload Photos
    ↓
Write Instruction
    ↓
Add Next Step
    ↓
Publish / Share
```

The application must also work on desktop browsers.

A native iOS or Android application is not required for the MVP.

PWA support may be considered as a later enhancement.

## Authentication and Entry Navigation

The frontend checks the current authentication status
using GET /api/auth/me.

- Unauthenticated visitors entering the main application
  route see the Welcome screen.
- Authenticated managers entering the main application
  route see the Manager Dashboard.
- Welcome provides access to Login and Registration.
- Successful registration redirects to Login.
- Successful login redirects to the Manager Dashboard.
- Logout and Session expiration redirect to Login.
- Unauthenticated access to protected manager routes
  redirects to Login.
- Public viewer routes bypass manager authentication navigation.
- Network and server errors must not automatically be treated
  as an unauthenticated Session.

The Welcome screen is a permanent public entry screen,
not a one-time onboarding screen.

No persistent onboarding state is required.

Frontend route protection improves navigation but does
not replace backend authorization.

---

# 4. Backend

## Technology

**Java + Spring Boot**

The backend contains the application's business logic.

Examples:

- Determine whether a user may edit a guide.
- Create a managed profile.
- Save a guide to a library.
- Move a guide into a folder.
- Enable or disable guide sharing.
- Return the correct ordered steps.
- Prevent unauthorized users from modifying guides.

The frontend should not be responsible for enforcing these rules.

---

# 5. Backend Layers

The backend will use a layered structure:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
Database
```

## Controller

The Controller receives HTTP requests from the frontend.

Example:

```text
DELETE /guides/15
```

The Controller understands that the client wants to delete Guide 15.

It should not contain the main business logic.

---

## Service

The Service contains the application's business rules.

For example, when deleting a guide:

```text
User requests deletion
        ↓
GuideService checks ownership
        ↓
Is the current user the Guide owner?
       / \
     Yes  No
      │    │
   Delete  Reject
```

This is where rules such as:

> Only the owner of a Guide may delete it.

should be enforced.

---

## Repository

The Repository is responsible for communicating with the database.

Examples:

- Find Guide by ID
- Save User
- Find Steps belonging to a Guide
- Delete Folder
- Retrieve Guides from a Library

The Repository should not decide whether a user is allowed to perform an operation.

That belongs to the Service layer.

---

# 6. Database

## Technology

**PostgreSQL**

PostgreSQL will store structured application data.

Examples:

- Users
- Managed profiles
- Libraries
- Folders
- Guides
- Steps
- Image references
- Sharing information

The detailed relational model is defined in:

`db-design.md`

---

# 7. Image Storage

Guide images will be stored separately from PostgreSQL.

Conceptually:

```text
StepImage
-------------------------
id
step_id
image_url
```

The database stores information about the image and its location.

The actual image file is stored by an image/file storage system.

```text
Spring Boot
     │
     ├── PostgreSQL
     │      └── image_url
     │
     └── Image Storage
            └── actual image
```

The storage provider is intentionally **TBD**.

We will select one before implementing production image uploads.

---

# 8. Frontend ↔ Backend Communication

React and Spring Boot will communicate using a **REST API over HTTP**.

Example:

A user opens Guide 15.

```text
React

"Give me Guide 15"
        │
        ▼
GET /api/guides/15
        │
        ▼
Spring Boot
        │
        ▼
GuideService
        │
        ▼
GuideRepository
        │
        ▼
PostgreSQL
```

The Backend then returns data to React.

Conceptually:

```text
{
  "id": 15,
  "title": "How to Restart the Router",
  "description": "...",
  "steps": [...]
}
```

The frontend uses this data to display the guide.

The exact API endpoints and request/response structures will be defined in:

`api-spec.md`

---

# 9. Authentication and Authorization

## Authentication

EasyGuide uses Spring Security and server-side HTTP Sessions to authenticate registered managers.

The browser stores a Session Cookie that identifies the Session.

The backend obtains the authenticated manager identity from the Spring Security context.

JWT-based authentication is not required for the MVP.

## Password Security

- Passwords are hashed using BCrypt.
- Plaintext passwords must never be stored or logged.
- Email addresses are normalized before registration and login.
- Email uniqueness is enforced by the database.

## Session Security

- Sessions expire after 60 minutes of inactivity.
- The Session ID is rotated after successful login.
- Logout invalidates the server-side Session.
- Session Cookies use HttpOnly and SameSite=Lax.
- Production requires HTTPS and Secure Cookies.
- Persistent remember-me authentication is outside the MVP scope.

## CSRF Protection

Spring Security validates CSRF tokens for state-changing requests.

The expected CSRF token is associated with the HTTP Session.

React obtains the token from the backend, stores it in memory, and includes it in the X-CSRF-TOKEN request header.

Missing or invalid tokens are rejected before the request reaches the Controller.

## Authorization

Authentication determines who the current manager is.

Authorization determines which resources that manager is allowed to access.

- Private Guide and Step endpoints require authentication.
- Resource ownership is enforced in the Service layer.
- Guide ownership is assigned by the backend.
- The frontend cannot override the authenticated identity.
- Step authorization follows the parent Guide's ownership.
- Inaccessible resources return 404 Not Found.

## Development Identity

The development-only user identity is replaced during Phase 5.

Development authentication bypasses must not remain available after the authenticated flow is implemented.

## Public Access

Managed Profile viewers and public Guide readers do not require manager authentication.

Their access is read-only and follows separately defined link-based authorization rules.

# 10. Public Guide Access

A Guide is private by default.

When sharing is enabled, the owner receives a public link.

Conceptually:

```text
Public Link
     │
     ▼
React
     │
     ▼
Public Guide API
     │
     ▼
Spring Boot
     │
     ├── Is sharing enabled?
     ├── Is the share token valid?
     │
     ▼
Return Guide
```

A person opening a public guide does not need an EasyGuide account.

Public access is read-only.

---

# 11. Managed Profiles

Managed Profiles are not full registered users in the MVP.

A registered user manages them.

Example:

```text
Maya
 │
 ├── Maya's Library
 │
 ├── Mom
 │    └── Mom's Library
 │
 └── Grandma
      └── Grandma's Library
```

The exact mechanism by which Grandma directly accesses her managed profile is still TBD.

Possible approaches will be evaluated before implementation.

---

# 12. Error Handling

The Backend should return clear and consistent errors.

Examples:

```text
Guide not found
Unauthorized
Forbidden
Invalid input
Share link disabled
```

Internal technical errors should not expose sensitive implementation details to users.

---

# 13. Logging

The backend should include useful logging for important events and failures.

Examples:

- Unexpected backend errors
- Failed image uploads
- Invalid public share access
- Authentication failures

Sensitive information such as passwords must never be logged.

---

# 14. Testing Strategy

## Unit Tests

Business logic in Services should be unit tested.

Example:

```text
Given:
Maya does not own Guide 15

When:
Maya attempts to delete Guide 15

Then:
The operation is rejected.
```

External dependencies should be mocked where appropriate.

## Integration Tests

Integration tests should cover important flows between:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
Database
```

Important flows include:

- User authentication
- Guide creation
- Guide editing
- Guide deletion
- Saving guides
- Folder operations
- Public sharing

---

# 15. Deployment

EasyGuide will eventually be deployed online so that it can be demonstrated from a real URL.

Deployment provider(s) are currently TBD.

The deployment architecture will include:

```text
Frontend
Backend
PostgreSQL
Image Storage
```

Docker will be used where it provides practical value, especially for consistent local development and deployment.

The MVP will not use unnecessary infrastructure such as:

- Microservices
- Kubernetes
- Redis
- Message queues

These technologies are not currently required by the product.

---

# 16. Architecture Principles

EasyGuide should follow these principles:

### Keep business logic in the Backend

React displays and collects information.

Spring Boot decides what operations are allowed.

### Separate responsibilities

Controllers handle HTTP.

Services handle business logic.

Repositories handle database access.

### Keep the MVP simple

Do not introduce infrastructure without a concrete requirement.

### Design for mobile creation

Creating guides from a phone is a core product requirement, not an afterthought.

### Protect ownership

Saving or viewing a Guide must never automatically grant edit permission.

---

# 17. Current Technology Stack

| Area             | Technology         |
| ---------------- | ------------------ |
| Frontend         | React              |
| Backend          | Java + Spring Boot |
| Database         | PostgreSQL         |
| API              | REST / HTTP        |
| Version Control  | Git + GitHub       |
| Containerization | Docker             |
| Image Storage    | TBD                |
| Authentication   | Spring Security + HTTP Session + Cookie          |
| Deployment       | TBD                |

---

# 18. Open Architecture Decisions

The following decisions remain open:

1. Image storage provider
2. Deployment providers
3. Managed Profile direct-access mechanism
4. Exact React project tooling
5. Production image upload flow
6. Whether PWA support will be added after the MVP

These should be documented in `decisions.md` when finalized.
