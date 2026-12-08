# EasyGuide — Product Specification

**Project:** EasyGuide  
**Document type:** Product Requirements Specification  
**Status:** MVP requirements — implementation in progress

---

## 1. Product Overview

EasyGuide is a mobile-first web application for creating, organizing, and sharing simple visual step-by-step guides.

The application is designed to help people complete everyday digital and practical tasks independently, especially people who benefit from clear, accessible instructions.

A registered user can create guides and organize them into libraries and folders.

Registered users can also manage guide libraries for other people, such as parents or grandparents, without requiring those people to register for their own accounts.

Guides can be read one step at a time and may include images to make instructions easier to understand.

## 2. Product Goals

EasyGuide aims to:

- Make it easy to create visual guides using a mobile phone.
- Present instructions clearly, one step at a time.
- Help guide readers complete tasks independently.
- Allow registered users to organize guides into libraries and folders.
- Allow registered users to manage guide collections for other people.
- Enable read-only guide sharing through links.
- Keep the interface simple, accessible, and suitable for mobile devices.

## 3. User Types

### 3.1 Registered Manager

A registered manager has an EasyGuide account.

A manager can:

- Register and log in.
- Create, edit, and delete their own guides.
- Add, edit, delete, and reorder guide steps.
- Manage their personal guide library.
- Create and manage folders.
- Save guides to supported libraries.
- Create and manage Managed Profiles.
- Organize guides for Managed Profiles.
- Share guides using supported sharing mechanisms.

A manager cannot edit or delete a guide owned by another manager merely because that guide appears in their library.

### 3.2 Managed Profile Viewer

A Managed Profile represents someone whose guide collection is managed by a registered manager.

For example, a manager may create a profile for a parent or grandparent.

A Managed Profile viewer:

- Does not need a registered EasyGuide account.
- Can access the associated library using a valid personal access link.
- Can browse the guides and folders made available to them.
- Can read guides.
- Cannot create, edit, delete, or reorder guides.
- Cannot manage folders or library contents.

The technical mechanism for Managed Profile access links will be defined before the relevant implementation phase.

### 3.3 Public Guide Reader

A public guide reader opens a shared guide link.

A public reader:

- Does not need an EasyGuide account.
- Can read a guide while its sharing link is valid and enabled.
- Cannot edit or delete the guide.
- Does not gain access to the guide owner's private management features.

## 4. MVP Scope

The EasyGuide MVP includes the following product capabilities:

1. Manager registration and authentication.
2. Manager Dashboard.
3. Guide creation, editing, and deletion.
4. Ordered guide steps.
5. Guide reading, one step at a time.
6. Personal guide libraries.
7. Folders within libraries.
8. Managed Profiles and their libraries.
9. Multiple ordered images per step.
10. Public read-only guide sharing.
11. Read-only Managed Profile access through personal links.
12. Mobile-first, Hebrew RTL user experience.

The implementation is divided into phases. A feature being included in the MVP does not mean it has already been implemented.

## 5. Registration and Authentication

### 5.1 Registration

A new manager can register using:

- Display name.
- Email address.
- Password.

Requirements:

- Name must not be blank.
- Email must have a valid format.
- Email addresses must be unique after normalization.
- Passwords must contain at least 12 characters.
- Passwords must not exceed 72 UTF-8 bytes.
- Passwords exceeding the supported limit are rejected without truncation.
- Passwords may contain Hebrew, English, spaces, and special characters.
- Uppercase letters, numbers, and special characters are not mandatory.
- Passwords must be stored securely as hashes, never as plaintext.

After successful registration, the manager is directed to the Login screen.

Registration does not automatically log the manager in.

### 5.2 Login

A registered manager can log in using an email address and password.

After successful login, the manager is directed to the Manager Dashboard.

Invalid login credentials must not reveal whether a particular email address exists.

### 5.3 Logout

A logged-in manager can log out.

After logout, the manager is directed to the Login screen.

The previous authenticated session must no longer provide access to private manager features.

### 5.4 Session Behavior

Manager sessions expire after 60 minutes of inactivity.

When a session expires during authenticated use:

- Private management operations are no longer available.
- The manager is directed to Login.
- The application must not treat unrelated network or server failures as proof that the session has expired.

Persistent remember-me login is outside the MVP scope.

### 5.5 Authorization

Only an authenticated manager may access private management features.

A manager may edit or delete only guides they own.

Saving another manager's guide to a library does not grant editing rights.

Managed Profile viewers and public guide readers use separate read-only access mechanisms and do not require manager login.

## 6. Welcome and Entry Navigation

The Welcome screen is a permanent public entry screen, not a one-time onboarding screen.

Requirements:

- An unauthenticated visitor opening the main application route sees Welcome.
- An authenticated manager opening the main application route sees the Manager Dashboard.
- Welcome provides access to Login and Registration.
- Successful registration leads to Login.
- Successful login leads to the Manager Dashboard.
- Logout leads to Login.
- Session expiration during authenticated use leads to Login.
- An unauthenticated visitor attempting to open a protected manager route is directed to Login.
- Public guide and Managed Profile viewer links bypass manager authentication navigation.

The application does not need to store whether a visitor has previously completed onboarding.

## 7. Manager Dashboard

The Manager Dashboard is the main entry point for an authenticated manager.

It provides access to the manager's guides and relevant management actions.

The manager can:

- View their own guides.
- Open a guide for reading.
- Open an owned guide for editing.
- Start creating a new guide.
- Access additional library and profile management features as they become available.

The Dashboard must not expose another manager's private guides.

## 8. Guide Management

### 8.1 Create Guide

A registered manager can create a guide.

A guide contains:

- A required title.
- An optional description.
- An ordered collection of steps.

When a guide is created:

- The backend assigns its owner.
- The guide receives a unique identifier.
- Sharing is disabled by default.

### 8.2 Edit Guide

The guide owner can update:

- Guide title.
- Guide description.
- Guide steps.

Editing an existing guide updates the original guide.

If that guide appears in multiple libraries, readers see the updated content.

### 8.3 Delete Guide

Only the guide owner can delete it.

Deleting a guide removes it from the libraries where it appears and removes its associated steps and images.

The exact database deletion strategy is defined separately.

### 8.4 Guide Ownership

Every guide has exactly one registered manager as its owner.

Saving a guide to another library does not transfer ownership.

A manager cannot change ownership through ordinary guide editing operations.

## 9. Step Management

A guide consists of ordered steps.

Each step contains:

- A required title.
- An optional description.
- Zero or more images when image support is implemented.

The guide owner can:

- Add a step.
- Edit a step.
- Delete a step.
- Reorder steps.

Step ordering requirements:

- Positions begin at 1.
- Positions remain consecutive.
- New steps are appended to the end.
- Deleting a step closes the remaining position gap.
- Reordering changes step order without changing step content.
- A step belongs to exactly one guide.

Steps cannot be moved between guides through the MVP Step API.

## 10. Guide Reading

Guide reading must be simple and suitable for mobile devices.

Requirements:

- Display one step at a time.
- Clearly show the current step.
- Allow navigation to the next step.
- Allow navigation to the previous step.
- Prevent navigation beyond the first or last step.
- Display the step's title, description, and available images.
- Keep the reader interface read-only.

The same Guide Reader experience should be reused where practical for:

- A manager reading their own guide.
- A manager previewing a guide during editing.
- A Managed Profile viewer reading a guide.
- A public reader opening a shared guide.

### 10.1 Return Navigation

When the reader is opened from another application screen, returning should lead back to the appropriate origin when that origin is valid.

Examples include:

- Manager Dashboard.
- Guide editing preview.
- Folder or library view.
- Managed Profile library.

Navigation context must not allow unsafe or arbitrary redirects.

If the original destination is unavailable or invalid, the application must use an appropriate safe fallback.

## 11. Personal Libraries

Every registered manager has a personal guide library.

A library can contain:

- Guides displayed directly in the library.
- Folders.
- Guides organized inside folders.

A guide may appear in multiple libraries without creating copies of the original guide.

Library membership does not change guide ownership.

The exact database representation of library ownership and membership is defined in `db-design.md` and will be finalized before implementation.

## 12. Folders

Folders organize guides within a library.

Requirements:

- A library can contain multiple folders.
- A folder belongs to one library.
- A guide saved in a library may appear directly in that library.
- Alternatively, the guide may appear inside one folder in that library.
- A guide can belong to at most one folder within a particular library.
- Moving a guide between the library root and a folder does not change guide ownership.
- Deleting a folder does not delete its guides.
- Guides from a deleted folder become directly visible in the same library.

## 13. Managed Profiles

A registered manager can create and manage Managed Profiles.

Each Managed Profile:

- Has a name.
- Belongs to one registered manager.
- Has its own guide library.
- Does not require a separate registered user account.

A manager can organize guides and folders for the profile.

A viewer with valid access can read the profile's library and guides without logging in as a manager.

Viewer access is read-only.

Deleting a Managed Profile removes its profile-specific library, folders, and saved-guide relationships.

Deleting a Managed Profile must not delete guides owned elsewhere.

The exact personal-link access mechanism remains an implementation decision.

## 14. Step Images

Each guide step may contain multiple images.

Requirements:

- A step may contain zero, one, or multiple images.
- Images have an explicit order within the step.
- Image order is independent of step order.
- A guide owner can add, replace, remove, and reorder step images when image management is implemented.
- Images appear in the appropriate step while reading a guide.
- Images are stored outside the relational database.
- The database stores references to the image storage location.

Image storage provider and cleanup details remain implementation decisions.

## 15. Public Guide Sharing

Guides are private by default.

A guide owner can enable sharing for an owned guide.

When sharing is enabled:

- A shareable link provides read-only access to the guide.
- Readers do not need registered accounts.
- Readers cannot modify guide content.

When sharing is disabled:

- The public link must stop providing access.

Sharing does not change guide ownership.

Public guide access must not expose private management operations.

## 16. User Experience and Accessibility

### 16.1 Mobile-First

EasyGuide is designed primarily for mobile use.

Guide creation and reading should be comfortable on a phone.

The application must also work in desktop browsers.

A native iOS or Android application is not required for the MVP.

PWA support may be considered later.

### 16.2 Language and Layout

The MVP interface uses Hebrew and right-to-left layout.

Navigation, forms, guide editing, and guide reading must support RTL presentation.

### 16.3 Simplicity

The interface should prioritize:

- Clear labels.
- Readable text.
- Large, easy-to-use controls.
- Consistent navigation.
- Simple forms.
- Clear loading, success, and error feedback.
- Minimal unnecessary complexity for guide readers.

## 17. Security and Privacy Requirements

- Private management features require manager authentication.
- Guide ownership must be enforced by the backend.
- A frontend route restriction is not a substitute for backend authorization.
- Passwords must never be stored or logged as plaintext.
- Authentication responses must not expose password hashes.
- Manager sessions must be protected appropriately.
- State-changing authenticated requests require CSRF protection.
- Public access is limited to resources explicitly made available through valid links.
- Invalid or disabled sharing links must not grant access.
- Missing or inaccessible private resources must not expose another manager's data.
- Production authentication must use HTTPS.

The detailed authentication and API security contracts are defined in `architecture.md`, `api-spec.md`, and `decisions.md`.

## 18. Out of Scope for the MVP

The following are not required for the MVP:

- Native iOS application.
- Native Android application.
- Mandatory PWA installation.
- JWT-based manager authentication.
- Persistent remember-me authentication.
- Separate registered accounts for Managed Profile viewers.
- Guide editing by public readers or Managed Profile viewers.

Additional capabilities may be considered after the MVP is complete.

## 19. Implementation Phases

The implementation plan is tracked in `tasks.md`.

The current planned sequence includes:

| Phase | Focus |
|---|---|
| 1 | Project setup and infrastructure |
| 2 | Guide backend |
| 3 | Step backend |
| 4 | Frontend guide creation, editing, and reading |
| 5 | Users and authentication |
| 6 | Libraries and folders |
| 7 | Managed Profiles |
| 8 | Step images |
| 9 | Sharing |

The exact task completion status is maintained in `tasks.md`, not in this document.

## 20. Open Product and Implementation Questions

The following details remain open or require confirmation before their corresponding implementation phases:

- Exact Library ownership representation.
- Exact representation of a guide's optional folder location.
- Image storage provider.
- Image deletion and external storage cleanup strategy.
- Database cascade strategy.
- Whether guide deletion requires soft deletion or permanent deletion.
- Technical mechanism for Managed Profile personal access links.
- Exact frontend tooling and deployment details where not yet finalized.
- PWA support after the MVP.

Authentication behavior, password rules, session behavior, and CSRF protection have already been defined in Decisions 011–014 and are not open product decisions.

## 21. Related Documents

- `architecture.md` — system structure and technical architecture.
- `db-design.md` — entities, relationships, and data rules.
- `api-spec.md` — frontend/backend API contracts.
- `decisions.md` — accepted architectural and product decisions.
- `tasks.md` — implementation phases and task tracking.

This specification describes what EasyGuide must provide.

Technical implementation details belong in the related architecture, database, API, and decision documents.