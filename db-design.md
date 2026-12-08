# EasyGuide — Database Design

## 1. Purpose

This document describes the initial database design for the EasyGuide MVP.

EasyGuide uses a relational database. The planned database is PostgreSQL.

The database should support:

- Registered users
- Managed profiles
- Guide libraries
- Folders
- Guides
- Guide steps
- Multiple images per step
- Saving guides to libraries
- Organizing guides into folders
- Public guide sharing

---

## 2. Main Entities

### User

Represents a registered EasyGuide user.

| Field | Description |
|---|---|
| `id` | Unique user identifier |
| `name` | User's display name |
| `email` | User's normalized email address |
| `password_hash` | BCrypt password hash |
| `created_at` | Account creation time |

**Rules**

- Email must be unique.
- Passwords must never be stored as plain text.
- A user can create guides.
- A user can create managed profiles.
- A user has a personal guide library.

#### Authentication Data Rules — Phase 5

- Registration requires a name, email address, and password.
- Email addresses are normalized using `trim()` and `toLowerCase(Locale.ROOT)`.
- The same email normalization is applied during registration and login.
- The database enforces uniqueness of normalized email addresses.
- Passwords must contain at least 12 characters.
- Passwords must not exceed 72 UTF-8 bytes.
- Passwords exceeding the supported limit must be rejected without truncation.
- Passwords may contain Hebrew, English, spaces, and special characters.
- No mandatory character composition rules are required.
- Passwords are hashed using BCrypt before storage.
- Plaintext passwords must never be persisted or logged.
- Password hashes must never be returned in API responses.
- The server manages authenticated HTTP Sessions.
- CSRF tokens are associated with HTTP Sessions.
- No dedicated Session or CSRF token database table is required for the MVP.
- No onboarding completion field is required.
- Guide ownership continues to reference the registered User.
- The development-only user identity is replaced by authenticated manager identity during Phase 5.

The authentication mechanism is defined in Decisions 011–014 of `decisions.md`.

The API contract is defined in `api-spec.md`.

### ManagedProfile

Represents a person whose guides are managed by a registered user.

Examples include Mom, Dad, or Grandma.

A ManagedProfile is not a full EasyGuide user account in the MVP.

| Field | Description |
|---|---|
| `id` | Unique profile identifier |
| `owner_id` | User who manages this profile |
| `name` | Profile name |
| `created_at` | Profile creation time |

**Relationship**

`User 1 ──────── * ManagedProfile`

One user can manage multiple profiles. Each managed profile has exactly one managing user.

---

## 3. Library

A Library represents the collection of guides available to a user or managed profile.

Both registered users and managed profiles can have a library.

Conceptually:

- User → Library
- ManagedProfile → Library

A library can contain:

- Guides directly
- Folders
- Guides organized inside those folders

**Example: Grandma's Library**

```text
Grandma's Library
├── Restart the Router
├── TV
│   ├── Open Netflix
│   └── Switch to HDMI
└── Phone
    └── Make a WhatsApp Video Call
```

**Library fields**

| Field | Description |
|---|---|
| `id` | Unique library identifier |
| Ownership fields | TBD during implementation design |
| `created_at` | Library creation time |

**Open implementation decision**

The exact database representation for associating a Library with either a User or ManagedProfile will be finalized before implementation.

The product requirement is already fixed: every registered user and every managed profile has its own guide library.

---

## 4. Folder

Folders organize guides inside a library.

| Field | Description |
|---|---|
| `id` | Unique folder identifier |
| `library_id` | Library containing the folder |
| `name` | Folder name |
| `created_at` | Folder creation time |

**Relationship**

`Library 1 ──────── * Folder`

One library can contain multiple folders. A folder belongs to exactly one library.

---

## 5. Guide

Represents a visual step-by-step guide.

| Field | Description |
|---|---|
| `id` | Unique guide identifier |
| `owner_id` | User who owns the guide |
| `title` | Guide title |
| `description` | Optional guide description |
| `sharing_enabled` | Whether public link access is enabled |
| `share_token` | Unique value used for the public sharing link |
| `created_at` | Creation time |
| `updated_at` | Last update time |

**Ownership**

A guide always has one registered user as its owner.

`User 1 ──────── * Guide`

Saving a guide does not transfer ownership.

Only the owner may edit or delete the guide.

During Phase 5, the backend obtains the current manager identity from the Spring Security context.

The client cannot select or override the Guide owner.

Guide ownership is enforced in the Service layer.

---

## 6. Step

A Guide consists of ordered Steps.

| Field | Description |
|---|---|
| `id` | Unique step identifier |
| `guide_id` | Guide containing the step |
| `title` | Short step title |
| `description` | Step instruction/explanation |
| `position` | Position of the step inside the guide |

**Relationship**

`Guide 1 ──────── * Step`

One guide can contain multiple steps. Each step belongs to exactly one guide.

`position` determines the order in which steps are displayed.

### Step Ordering Rules — Phase 3

- Every Step belongs to exactly one Guide.
- `position` is a positive integer starting at 1.
- Positions are consecutive and unique within a Guide.
- Creating a Step appends it to the end of the Guide.
- Deleting a Step closes any gap in the remaining positions.
- Reordering Steps updates their positions without changing their content or ownership.
- Reordering must be performed atomically.
- Steps are always retrieved in ascending position order.
- Position uniqueness, concurrent modifications, and database transaction details must be resolved during implementation design.

### Step Editing

The Guide owner may:

- Add Steps.
- Update Step titles and descriptions.
- Delete Steps.
- Reorder Steps.

Steps cannot be transferred between Guides through the MVP Step API.

Step authorization follows the parent Guide's ownership rules.

### Step Images

Each Step may have zero, one, or multiple images.

Image ordering is independent of Step ordering:

- `Step.position` controls the order of Steps within a Guide.
- `StepImage.position` controls the order of images within a Step.

Image upload and storage are implemented in Phase 8.

### Step Deletion

Deleting a Step must also remove its associated StepImage records and stored image references when image support is implemented.

The exact database cascade strategy and external image cleanup mechanism remain open decisions.

Deleting a Guide must remove its Steps and their associated images, as already required by the Guide deletion rules.

---

## 7. StepImage

A step may contain zero, one, or multiple images.

| Field | Description |
|---|---|
| `id` | Unique image identifier |
| `step_id` | Step containing the image |
| `image_url` | Location of the stored image |
| `position` | Image order within the step |

**Relationship**

`Step 1 ──────── * StepImage`

The actual image file will not be stored directly inside the relational database.

The database stores a reference to its storage location.

The image storage provider is TBD.

---

## 8. Library and Guide Relationship

The same Guide may appear in multiple libraries without creating copies of the Guide.

**Example**

Guide #15, "How to Open Netflix", may appear in both Maya's Library and Grandma's Library.

Editing Guide #15 changes the original guide, so all viewers see its updated content.

A relationship between Library and Guide therefore needs to be stored.

Conceptually:

**LibraryGuide**

| Field |
|---|
| `library_id` |
| `guide_id` |

Each record means that the guide is available in the library.

This creates a many-to-many relationship:

`Library * ──────── * Guide`

---

## 9. Guide Location Inside a Library

A guide saved to a library may be:

1. Displayed directly in the library.
2. Placed inside one folder in that library.

**Example**

```text
Grandma's Library
├── Restart Router
└── TV
    └── Open Netflix
```

For the MVP, a Guide can belong to at most one Folder within a specific Library.

Moving a guide into a folder changes where it is displayed.

It does not change:

- Guide ownership
- Guide contents
- The fact that the guide belongs to the library

The exact relational representation of the optional folder location will be finalized before database implementation.

---

## 10. Sharing

Guides are private by default.

When the owner enables sharing:

`sharing_enabled = true`

The public share link uses the Guide's unique `share_token`.

Anyone with a valid enabled link may read the guide without creating an account.

They may not edit it.

When sharing is disabled:

`sharing_enabled = false`

The public link must stop providing access.

---

## 11. Deletion Rules

### Delete Guide

Only the Guide owner may delete it.

Deleting a Guide removes its relationships with all libraries and folders.

The Guide's Steps and StepImages are also removed.

### Delete Folder

Deleting a Folder does not delete its Guides.

Guides previously located in the Folder become directly visible in the same Library.

### Delete Managed Profile

Deleting a ManagedProfile removes:

- The ManagedProfile
- Its Library
- Its Folders
- Its saved Guide relationships

It does not delete the Guides themselves.

---

## 12. Relationship Summary

```text
User
│
├── owns ────────────────→ Guide
│                           │
│                           └── Step
│                                │
│                                └── StepImage
│
├──→ Library
│      │
│      ├── Folder
│      │
│      └── saved Guides
│
└──→ ManagedProfile
       │
       └──→ Library
              │
              ├── Folder
              └── saved Guides
```

---

## 13. Important Business Rules

1. Only a Guide owner can edit or delete the Guide.
2. Saving a Guide does not grant edit permission.
3. A Guide can appear in multiple libraries.
4. Updating a Guide updates what all viewers see.
5. A Guide may appear directly in a Library.
6. A Guide may instead be organized into one Folder within that Library.
7. Deleting a Folder does not delete its Guides.
8. Deleting a ManagedProfile does not delete Guides owned elsewhere.
9. Public sharing can be enabled or disabled by the Guide owner.
10. A Step may contain multiple ordered images.
11. Registered managers must authenticate to access private management features.
12. Guide and Step authorization is enforced in the Service layer.
13. Passwords are stored as BCrypt hashes, never as plaintext.
14. Normalized email addresses must be unique.
15. Managed Profile viewers do not require manager authentication.
16. Public sharing and Managed Profile access are read-only.
17. No persistent onboarding completion state is required.

---

## 14. Decisions Still Open

The following implementation details are intentionally not finalized yet:

- Exact Library ownership representation
- Exact representation of a Guide's optional Folder location
- Image storage provider
- Database cascade strategy for deletion
- Whether deleted Guides require soft deletion or permanent deletion

These decisions should be resolved before implementing the corresponding database features.

Authentication has been specified for Phase 5 in Decisions 011–014 and is no longer an open architecture decision.