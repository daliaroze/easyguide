# EasyGuide — Architecture Decisions

This document records technical decisions made during the development of EasyGuide.

Each decision should explain the context, the chosen approach, and its consequences.

## Decision 001 — Technology Stack

**Status:** Accepted

**Decision:** Use React for the frontend, Java with Spring Boot for the backend, and PostgreSQL for the relational database.

**Reason:** This stack supports a clear client-server architecture and allows the project to demonstrate full-stack development skills.

## Decision 002 — Layered Backend Architecture

**Status:** Accepted

**Decision:** Organize backend functionality into Controller, Service, and Repository layers.

**Reason:** Separate HTTP handling, business logic, and database access to improve readability, maintainability, and testability.

## Decision 003 — Guide Ownership Before Authentication

**Status:** Accepted

**Context:** Guide CRUD is scheduled for Phase 2, while registration and authentication are scheduled for Phase 5. However, the database design requires every Guide to have a registered user as its owner.

**Decision:** Use a fixed development-only user identity during local development.

- Every Guide must have an owner.
- The client cannot choose the Guide owner.
- Guide creation assigns ownership through a backend current-user mechanism.
- The Service layer checks ownership before updates and deletions.
- The development-only identity must never be enabled in production.
- Phase 5 replaces this mechanism with authenticated user identity.

**Consequence:** We can implement Guide CRUD before authentication without abandoning the ownership model.

## Decision 004 — Step Creation and Ordering

**Status:** Accepted

**Context:**

EasyGuide Guides consist of ordered Steps. Guide owners need to create, edit, delete, and rearrange Steps while editing a Guide.

**Decision:**

- Each Step belongs to exactly one Guide.
- New Steps are automatically appended to the end of the Guide.
- Step positions start at 1 and remain consecutive.
- Guide owners can reorder existing Steps through a dedicated API endpoint.
- The reorder request supplies the complete desired sequence of Step IDs.
- The backend validates that all IDs belong to the Guide and that every existing Step appears exactly once.
- Reordering is atomic.
- Deleting a Step causes remaining positions to be updated.
- Step access follows the parent Guide's ownership rules.

**Reason:**

This keeps Step creation simple while allowing full editing and reordering later. It also prevents the frontend from independently assigning conflicting positions.

**Consequences:**

- The Service layer owns Step ordering logic.
- The Repository layer supports retrieving Steps in order.
- The API provides a dedicated reorder operation.
- Database constraints and concurrent ordering changes must be addressed before implementation.

## Decision 005 — Separate Step and Image Implementation Phases

**Status:** Accepted

**Context:**

EasyGuide is a visual guide application. A Step may contain multiple ordered images, but image storage requires additional infrastructure and design decisions.

**Decision:**

- Phase 3 implements Step content and Step ordering.
- Phase 8 implements Step images, image upload, image replacement, and image ordering.
- The database design retains the planned one-to-many relationship between Step and StepImage.
- Step ordering and image ordering are independent.
- No image storage provider is selected at this stage.

**Reason:**

Separating these phases reduces implementation complexity without losing the product requirement for visual, multi-image Steps.

**Consequences:**

- Phase 3 can be completed without image storage.
- Phase 8 will extend the Step functionality.
- Image storage, cleanup, and deletion behavior must be finalized before Phase 8 implementation.

## Decision 006 — Step Deletion Strategy

**Status:** Accepted

**Context:**

Each Step belongs to exactly one Guide. Deleting a Step or Guide must not leave inconsistent data.

**Decision:**

- Steps are permanently deleted in the MVP (hard deletion).
- The `steps.guide_id` foreign key uses `ON DELETE CASCADE`.
- Deleting a Guide automatically deletes its Steps at the database level.
- Deleting an individual Step is handled by the Service layer.
- After deleting a Step, the Service renumbers the remaining Steps to keep positions consecutive, starting at 1.
- Step deletion and position updates are performed in one transaction.
- When StepImages are implemented, their deletion and external image cleanup behavior will be defined separately.

**Reason:**

This keeps the MVP simple, prevents orphan Steps, and preserves consistent ordering.

**Consequences:**

- Deleted Steps cannot be restored through the MVP.
- The database enforces the parent-child relationship.
- Step ordering logic remains in the Service layer.


## Decision 007 — Managed Profiles and Passwordless Access

**Status:** Accepted

**Context:**

EasyGuide is designed to help older adults and people who need assistance with digital tasks. Requiring these users to register, remember passwords, or log in would create unnecessary barriers.

**Decision:**

- A registered user (manager) can create and manage multiple Managed Profiles.
- A Managed Profile is not an authentication account and does not require registration, a password, or login.
- Each Managed Profile has its own Library of Guides and Folders.
- The manager creates and maintains the content of each Managed Profile.
- A Managed Profile can be accessed through a unique, non-guessable personal link.
- Anyone with a valid personal link can view the corresponding Managed Profile's published content, but cannot edit or manage it.
- Managers must be able to revoke or regenerate access links.
- Access links must not expose internal database IDs as access credentials.
- The exact token storage, expiration, and revocation mechanisms will be finalized before implementation.

**Reason:**

The person receiving assistance should be able to open their Guides with as little effort as possible, while a trusted manager handles content creation and organization.

**Consequences:**

- Authentication is required for managers, but not for Managed Profile viewers.
- Managed Profiles are separate from registered User accounts.
- Access to a Managed Profile is read-only through its personal link.
- Authorization must distinguish between manager access and link-based viewer access.
- Managed Profile data and API contracts will be defined before Phase 7 implementation.

- A Managed Profile exists independently of its access link.
- Revoking or regenerating an access link does not delete the Managed Profile, its Library, Folders, or Guides.
- Access links grant read-only access and never grant permission to manage or edit content.

## Decision 008 — Welcome Screen and Manager Navigation

**Status:** Accepted

**Context:**

EasyGuide provides a welcoming and branded entry screen.
Tracking whether a visitor has previously completed onboarding
introduces unnecessary complexity for the MVP.

**Decision:**

- The Welcome screen serves as the application's public entry screen.
- Unauthenticated visitors opening the application's main entry
  route are directed to the Welcome screen.
- The Welcome screen provides navigation to Login and Registration.
- Authenticated managers are directed to the Manager Dashboard.
- Successful registration redirects the manager to Login.
- Successful login redirects the manager to the Manager Dashboard.
- Explicit logout redirects the manager to Login.
- Session expiration during authenticated use redirects the
  manager to Login.
- Unauthenticated access to protected manager routes redirects
  the visitor to Login.
- Managed Profile viewers bypass Welcome and Login and open
  their Library directly through their personal link.
- Public Guide links bypass the manager authentication flow.
- Onboarding completion is not persisted.

**Reason:**

This preserves the branded Welcome experience while simplifying
frontend navigation and avoiding unnecessary persistent state.

**Consequences:**

- No localStorage flag is required for onboarding.
- No onboarding completion field is required in the database.
- The application does not distinguish between new and returning
  unauthenticated visitors at the main entry route.
- Frontend navigation depends on authentication status and
  the requested route.
- Welcome, Login, Registration, Manager Dashboard, and
  Managed Profile Library remain separate screens.

## Decision 009 — Frontend Language, Accessibility, and Visual Design

**Status:** Accepted

**Context:**

EasyGuide is intended to make digital instructions easier to follow, especially for older adults. The interface should feel welcoming and modern while remaining simple and accessible.

**Decision:**

- The initial frontend language is Hebrew.
- The interface uses right-to-left (RTL) layout.
- The frontend is designed mobile-first and adapts to larger screens.
- The visual direction combines a warm, friendly appearance with high readability and accessibility.
- The initial color palette is:
    - Primary turquoise: `#087F8C`
    - Coral accent: `#FF8066`
    - Warm background: `#FFF6E9`
    - Dark text: `#183A43`
- Text and interactive controls must maintain sufficient color contrast.
- Buttons and touch targets should be large and easy to use.
- Navigation and wording should be simple and consistent.
- Managed Profile viewers receive a simplified, read-only interface.
- The palette may be refined after accessibility and mobile usability testing.

**Reason:**

The design should reduce confusion and make the application pleasant and approachable without sacrificing clarity.

**Consequences:**

- Shared frontend styles and components will follow these principles.
- RTL support must be considered from the beginning.
- Mobile usability and accessibility will be checked during frontend development.

## Decision 010 — Guide Reader Navigation and Return Context

**Status:** Accepted

**Context:**

A Guide can be opened for reading from multiple places in EasyGuide, including the Manager Dashboard, a Library Folder, and the Guide editing screen. Managed Profile viewers will also access Guides through their personal Libraries.

The reader must provide predictable navigation without confusing users or returning them to an unrelated screen.

**Decision:**

- Use a shared Guide Reader screen that displays one Step at a time.
- The reader is read-only and does not expose editing or deletion controls.
- Managers can open a Guide for reading from the Dashboard or Library.
- Managers can open a preview from the Guide editing screen.
- The reader's back button returns to the relevant originating screen:
  - Dashboard → Dashboard.
  - Library Folder → the originating Folder.
  - Guide editing screen → Guide editing screen.
  - Managed Profile Library → the viewer's Library.
- Pass return context through frontend navigation state when navigating between manager screens.
- Validate return destinations against permitted internal routes rather than trusting arbitrary URLs.
- Provide a safe fallback destination when return context is missing or invalid.
- Do not rely exclusively on browser history for the reader's back navigation.
- The exact navigation mechanism for Managed Profile viewers will be finalized when implementing link-based access.

**Reason:**

A shared reader avoids duplicated reading logic, while context-aware navigation lets users return naturally to the place where they found a Guide.

**Consequences:**

- The Guide Reader must support different entry points.
- Dashboard and Library navigation must pass appropriate return context.
- The reader's back button label should reflect its destination.
- Direct links and page refreshes must be handled safely.
- Library, Folder, and Managed Profile navigation will extend this behavior in later phases.

## Decision 011 — Session-Based Authentication for Managers

**Status:** Accepted

**Context:**

EasyGuide requires registered managers to create and manage Guides. During Phases 2–4, the backend uses a fixed development-only user identity.

Phase 5 introduces registration, login, logout, and authenticated access. Managed Profile viewers must continue to access shared content without registering or logging in.

**Decision:**

- Use Spring Security for authentication and request-level security.
- Use server-side HTTP Sessions with browser Cookies.
- Do not use JWT-based authentication in the MVP.
- Require authentication for private manager APIs.
- Derive the current manager identity from the Spring Security context.
- Never trust client-provided user IDs as authenticated identity.
- Enforce Guide and Step ownership in the Service layer.
- Replace the development-only user identity during Phase 5.
- Do not allow development authentication bypasses after authentication is implemented.
- Keep public read-only access separate from manager authentication.
- Define authentication endpoints and frontend integration in api-spec.md.

**Reason:**

Session-based authentication is suitable for the single-backend MVP architecture and avoids unnecessary JWT management complexity.

**Consequences:**

- The backend manages authenticated Sessions.
- The browser sends the Session Cookie with applicable requests.
- React supports registration, login, logout, and authentication state.
- Private Guide and Step APIs require authentication.
- Ownership validation remains mandatory.
- Managed Profile viewers do not require manager authentication.

## Decision 012 — Password and Email Handling

**Status:** Accepted

**Context:**

Manager accounts require secure password storage, consistent authentication, and unique email addresses.

**Decision:**

- Registration requires name, email, and password.
- Passwords must contain at least 12 characters.
- Passwords must not exceed 72 UTF-8 bytes.
- Reject passwords exceeding the supported limit without truncation.
- No mandatory character composition rules are required.
- Support Hebrew, English, and spaces in passwords.
- Hash passwords using BCrypt.
- Never store or log plaintext passwords.
- Normalize email addresses using trim() and toLowerCase(Locale.ROOT).
- Apply the same email normalization during registration and login.
- Enforce email uniqueness at the database level.
- Return a generic error for invalid login credentials.
- Successful registration does not automatically authenticate the manager.

**Reason:**

This provides secure credential storage and consistent account identification while keeping registration accessible.

**Consequences:**

- The backend validates password requirements.
- PostgreSQL stores password hashes.
- Normalized email addresses are used for authentication.
- Database constraints prevent duplicate email addresses.
- Registration and authentication remain separate operations.

## Decision 013 — Session Lifecycle and Cookie Security

**Status:** Accepted

**Context:**

Authenticated Sessions must remain usable during normal Guide editing while limiting unauthorized access.

**Decision:**

- Authenticated Sessions expire after 60 minutes of inactivity.
- Requests associated with the Session reset the inactivity timeout.
- Rotate the Session ID after successful login.
- Invalidate the server-side Session upon logout.
- Enable HttpOnly for Session Cookies.
- Use SameSite=Lax.
- Require Secure Cookies in production.
- Require HTTPS in production.
- Allow non-Secure Cookies during local HTTP development.
- Persistent remember-me authentication is outside the MVP scope.

**Reason:**

These settings balance security with the usability requirements of managers who create and edit Guides.

**Consequences:**

- Expired Sessions require authentication again.
- JavaScript cannot directly read HttpOnly Session Cookies.
- Cross-site Cookie transmission is restricted.
- Session ID rotation protects against Session Fixation.
- Development and production security configurations differ.

## Decision 014 — CSRF Protection

**Status:** Accepted

**Context:**

Session Cookies may be attached automatically by browsers. State-changing requests require protection against Cross-Site Request Forgery.

**Decision:**

- Keep Spring Security CSRF protection enabled.
- Associate CSRF tokens with HTTP Sessions.
- Expose GET /api/auth/csrf without requiring authentication.
- Store the received CSRF token in frontend memory.
- Send the token using the X-CSRF-TOKEN header.
- Validate CSRF tokens for POST, PUT, PATCH, and DELETE requests.
- Protect registration, login, and logout against CSRF.
- Return 403 Forbidden for missing or invalid CSRF tokens.
- Reuse CSRF tokens while valid.
- Retrieve a fresh token after successful login and logout.
- Invalidate associated CSRF tokens when Sessions expire or are invalidated.
- Prevent caching of CSRF token responses.

**Reason:**

CSRF validation protects state-changing requests from relying solely on automatically transmitted Cookies.

**Consequences:**

- Spring Security validates CSRF tokens before requests reach Controllers.
- The frontend attaches the token to state-changing requests.
- No database table is required for CSRF tokens.
- SameSite Cookie restrictions provide an additional layer of protection.

## Open Decisions

- Image storage provider
- Deployment providers
- Managed Profile access-link token storage, expiration, and revocation details
- Library ownership representation
- Guide location within a Library
- Database deletion and cascade strategy
- Soft deletion versus permanent deletion
- PWA support