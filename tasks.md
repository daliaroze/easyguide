# EasyGuide — Tasks

## Phase 1 — Project Setup

- [x] Create GitHub repository
- [x] Create project folder structure
- [x] Create Spring Boot backend
- [x] Connect backend to PostgreSQL
- [x] Verify backend runs locally
- [x] Create React frontend
- [x] Verify frontend runs locally
- [x] Add initial README

## Phase 2 — Guides Backend

- [x] Create Guide model/entity
- [x] Create Guide repository
- [x] Create Guide service
- [x] Create Guide controller
- [x] Implement create Guide
- [x] Implement get Guide
- [x] Implement update Guide
- [x] Implement delete Guide
- [x] Add unit tests

## Phase 3 — Steps

- [x] Finalize Step API specification
- [x] Finalize Step database constraints and deletion strategy
- [x] Create database migration for Steps
- [x] Create Step entity
- [x] Connect Step to Guide
- [x] Create Step repository
- [x] Create Step service
- [x] Implement Step creation (append to end)
- [x] Implement listing Steps in order
- [x] Implement Step editing
- [x] Implement Step deletion and position updates
- [x] Implement Step reordering
- [x] Enforce Guide ownership for Step operations
- [x] Create Step controller and DTOs
- [x] Add unit tests for Step business logic
- [x] Test Step API endpoints
- [x] Test Step ownership with a second user
- [ ] Test additional Step API edge cases

## Phase 4 — Frontend Basics

- [x] Define mobile-first UI layout and navigation
  - [x] Define initial mobile-first layout
  - [x] Build bottom navigation UI
  - [x] Implement working navigation between existing Phase 4 screens

- [x] Create shared frontend styles (typography, colors, buttons, spacing, RTL)
  - [x] Define initial global typography, colors, and RTL support
  - [x] Separate Welcome and Dashboard styles
  - [x] Define shared CSS color variables
  - [x] Create reusable primary and secondary button styles

- [x] Create Welcome screen UI
  - [x] Build WelcomePage component
  - [x] Add illustration and responsive styling
  - [x] Test Welcome screen on mobile-sized viewports

- [x] Create Manager Dashboard layout
  - [x] Build greeting and primary create-guide button
  - [x] Build statistics cards
  - [x] Build My Guides section
  - [x] Build Library and Managed Profiles shortcut cards
  - [x] Build bottom navigation component
  - [x] Add header branding/logo
  - [x] Refine spacing and responsive layout

- [x] Create basic Guide list (before Libraries and Folders)
  - [x] Display Guides returned by the backend
  - [x] Handle loading, error, and empty states
  - [x] Display real Guide count in Dashboard

- [x] Create Guide creation screen
- [x] Create Guide editing screen
  - [x] Display Guide details
  - [x] Add, edit, reorder, and delete Steps
  - [x] Edit Guide title and description

- [x] Create Step editor

- [x] Connect React to Guide API
  - [x] Configure Vite development proxy
  - [x] Implement GET /api/guides API client
  - [x] Connect Dashboard to Guide list API
  - [x] Connect Guide creation
  - [x] Connect Guide editing
  - [x] Connect Guide deletion

- [x] Connect React to Step API
  - [x] Fetch Guide Steps
  - [x] Create Step
  - [x] Update Step
  - [x] Reorder Steps
  - [x] Delete Step with confirmation
  - [x] Test persistence after page refresh
  - [x] Test deleting the last Step

- [x] Create one-step-at-a-time Guide reader
- [x] Test basic frontend flows on a mobile-sized screen

**Phase 4 scope:** Build the manager-facing interface using the existing development-only backend identity.

Authentication, Libraries, Folders, and Managed Profiles will be connected in their respective later phases.

The Welcome screen UI is implemented. Authentication-aware entry navigation will be completed in Phase 5.

Dashboard shortcuts and bottom navigation are currently visual placeholders until their destinations are implemented.

Phase 4 completed. Navigation between implemented screens is functional.

Library and Managed Profile navigation will be completed in later phases.

Shared CSS design tokens and button styles are implemented.

## Phase 5 — Users & Authentication

### 5.1 Authentication Planning

- [x] Define authentication mechanism and API contract
- [x] Document password validation and email normalization rules
- [x] Document Session, Cookie, and CSRF requirements
- [x] Define Welcome, Login, Registration, and Dashboard navigation behavior

### 5.2 Backend Security Configuration

- [x] Add and configure Spring Security
- [x] Configure BCrypt password hashing
- [x] Implement password validation
- [x] Implement email normalization
- [x] Configure HTTP Sessions and 60-minute inactivity timeout
- [x] Configure Session Cookie security
- [x] Configure Session ID rotation after login
- [x] Configure CSRF protection
- [x] Implement GET /api/auth/csrf
- [x] Configure JSON API authentication and authorization errors

### 5.3 Backend Authentication API

- [x] Implement registration
- [x] Implement login
- [x] Implement GET /api/auth/me
- [x] Implement logout
- [x] Ensure registration does not automatically authenticate the manager
- [x] Ensure logout invalidates the authenticated Session
- [x] Ensure authentication responses never expose password hashes

### 5.4 Backend Authorization

- [x] Protect private Guide endpoints
- [x] Protect private Step endpoints
- [x] Replace development-only user identity with authenticated identity
- [x] Verify Guide ownership using authenticated manager identity
- [x] Verify Step ownership through the parent Guide
- [x] Return 404 for missing or inaccessible Guides and Steps
- [ ] Keep public viewer access separate from manager authentication

### 5.5 Frontend Authentication

- [ ] Implement frontend authentication API client
- [ ] Implement CSRF token retrieval and in-memory handling
- [ ] Create Login screen
- [ ] Create Registration screen
- [ ] Implement frontend authentication state
- [ ] Connect Welcome screen to Login and Registration
- [ ] Show Welcome for unauthenticated visitors entering the main route
- [ ] Redirect authenticated managers directly to Manager Dashboard
- [ ] Redirect to Login after successful registration
- [ ] Redirect to Dashboard after successful login
- [ ] Implement frontend logout
- [ ] Protect private manager routes
- [ ] Redirect unauthenticated protected-route access to Login
- [ ] Handle Session expiration
- [ ] Distinguish network/server errors from unauthenticated Sessions
- [ ] Ensure public viewer routes bypass manager authentication navigation

### 5.6 Authentication and Authorization Testing

- [x] Add registration validation tests
- [x] Test duplicate email handling after normalization
- [x] Test password length and UTF-8 byte limit
- [x] Test successful and failed login
- [x] Test Session creation and Session ID rotation
- [x] Test logout invalidation
- [x] Verify the 60-minute Session timeout configuration
- [ ] Test Session expiration end-to-end (frontend handling, see below)
- [x] Test missing and invalid CSRF tokens
- [x] Test CSRF token refresh after login and logout
- [x] Test unauthenticated access to private APIs
- [x] Test Guide ownership with two authenticated managers
- [x] Test Step ownership with two authenticated managers
- [ ] Test frontend registration, login, and logout flows
- [ ] Test Welcome and Dashboard entry navigation
- [ ] Test protected frontend routes
- [ ] Test Session expiration handling in the frontend
- [ ] Test basic authentication flows on mobile-sized screens

**Backend security testing status:** 76 backend tests pass (20 existing + 56 new): `AuthServiceTest`, `AuthIntegrationTest`, `AuthorizationIntegrationTest` and `SessionCookieHttpIntegrationTest`. Integration tests run against the dedicated `easyguide_test` database using the `test` profile.

"Keep public viewer access separate from manager authentication" remains open until public viewer endpoints exist (Phases 7 and 9).

**Phase 5 scope:** Replace the development-only identity mechanism with real manager authentication using Spring Security, HTTP Sessions, Cookies, and CSRF protection.

The Welcome screen is a permanent public entry screen for unauthenticated visitors, not a one-time onboarding screen.

Public Guide readers and Managed Profile viewers do not require manager authentication.

## Phase 6 — Libraries & Folders

- [ ] Implement Library
- [ ] Save Guide to Library
- [ ] Create / rename / delete Folder
- [ ] Move Guide between Library root and Folder
- [ ] Build Library frontend

## Phase 7 — Managed Profiles

- [ ] Define Managed Profile data model and API
- [ ] Create Managed Profile
- [ ] Create a separate Library for each Managed Profile
- [ ] Display Managed Profiles in the Manager Dashboard
- [ ] Manage Guides and Folders for each Managed Profile
- [ ] Implement secure, unique access links for Managed Profiles
- [ ] Implement read-only access through personal links without login
- [ ] Allow managers to revoke and regenerate access links
- [ ] Build a simplified Managed Profile Library screen
- [ ] Ensure Managed Profile viewers cannot edit content
- [ ] Test Managed Profile ownership and access permissions
- [ ] Test revoked and invalid access links

## Phase 8 — Images

- [ ] Select image storage solution
- [ ] Implement image upload
- [ ] Support multiple images per Step
- [ ] Support image ordering
- [ ] Test mobile photo upload

## Phase 9 — Sharing

- [ ] Enable Guide sharing
- [ ] Generate public share link
- [ ] Build public Guide reader
- [ ] Disable sharing
- [ ] Verify public access is read-only

## Phase 10 — Quality & Deployment

- [ ] Improve error handling
- [ ] Add integration tests for critical flows
- [ ] Test mobile UX
- [ ] Add Docker configuration where useful
- [ ] Deploy frontend
- [ ] Deploy backend
- [ ] Deploy PostgreSQL
- [ ] Configure production image storage
- [ ] Add CI workflow
- [ ] Finish README
- [ ] Add screenshots and project architecture
- [ ] Verify live demo
