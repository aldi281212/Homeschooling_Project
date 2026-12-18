<div align="center">

<a id="top"></a>

<h1>HOMESCHOOLING</h1>

<h3>Organize Learning. Track Progress. Grow Together.</h3>

<p><strong>Personal Homeschooling Learning System</strong> — a local-first Java Swing desktop application that connects homeschool teachers and students through accounts, invitation codes, and a shared, role-aware learning workspace.</p>

<p>The interface is redesigned around an Apple Liquid Glass-inspired design language: a deep, softly lit glass canvas, layered translucent surfaces with luminous edges, soft ambient shadows, and a restrained indigo accent. The palette ships as a dark-first design system with a light token set selectable at launch.</p>

<p>
  <a href="https://openjdk.org/"><img src="https://skillicons.dev/icons?i=java&amp;theme=dark" alt="Java" width="44" height="44"></a>
  <a href="https://www.sqlite.org/"><img src="https://skillicons.dev/icons?i=sqlite&amp;theme=dark" alt="SQLite" width="44" height="44"></a>
  <a href="https://maven.apache.org/"><img src="https://skillicons.dev/icons?i=maven&amp;theme=dark" alt="Apache Maven" width="44" height="44"></a>
  <a href="https://git-scm.com/"><img src="https://skillicons.dev/icons?i=git&amp;theme=dark" alt="Git" width="44" height="44"></a>
  <a href="https://github.com/zrksyy"><img src="https://skillicons.dev/icons?i=github&amp;theme=dark" alt="GitHub" width="44" height="44"></a>
</p>

<p>
  <a href="https://openjdk.org/"><img src="https://img.shields.io/badge/Java-21-007396?logo=openjdk&amp;logoColor=white" alt="Java 21"></a>
  <a href="https://www.sqlite.org/"><img src="https://img.shields.io/badge/Database-SQLite-003B57?logo=sqlite&amp;logoColor=white" alt="Database: SQLite"></a>
  <a href="https://maven.apache.org/"><img src="https://img.shields.io/badge/Build-Maven-8C2136?logo=apache-maven&amp;logoColor=white" alt="Build: Maven"></a>
  <a href="https://junit.org/junit5/"><img src="https://img.shields.io/badge/Tests-JUnit_5-25A162?logo=junit5&amp;logoColor=white" alt="Tests: JUnit 5"></a>
  <a href="https://docs.oracle.com/javase/tutorial/uiswing/"><img src="https://img.shields.io/badge/UI-Java_Swing-6366F1" alt="UI: Java Swing"></a>
  <a href="#limitations"><img src="https://img.shields.io/badge/Status-prototype-8B5CF6" alt="Status: prototype"></a>
</p>

<p>
  <a href="https://github.com/zrksyy/Homeschooling_Project">Repository</a> ·
  <a href="https://github.com/zrksyy/Homeschooling_Project/issues">Issues</a> ·
  <a href="#contents">Contents</a> ·
  <a href="#ui-showcase">UI Showcase</a> ·
  <a href="#installation">Quick start</a>
</p>

</div>

---

<a id="contents"></a>

## Contents

1. [Overview](#overview)
2. [Features](#features)
3. [UI Showcase](#ui-showcase)
4. [Technology Stack](#technology-stack)
5. [Architecture](#architecture)
6. [Database](#database)
7. [Installation](#installation)
8. [Testing](#testing)
9. [OOP Concepts](#oop-concepts)
10. [Limitations](#limitations)
11. [Project Information](#project-information)

---

<a id="overview"></a>

## Overview

This application is a desktop tool for planning and tracking homeschooling. A teacher creates invitation codes, a student requests a connection, and once the teacher approves it both sides work with the same student-scoped records: subjects, learning materials, study schedules, tasks, goals, and evaluations. Dashboards, progress reports, and charts are computed from persisted SQLite data rather than hard-coded lists.

The interface uses an Apple **Liquid Glass-inspired** design system written in pure Java Swing: a deep glass canvas with soft ambient blooms, frosted translucent surfaces with luminous hairline edges and layered soft shadows, a restrained indigo accent, and a shared set of reusable components. Text stays fully opaque over the translucency so it remains readable in both themes. No web server, external database, or network account is required.

| At a glance | |
| --- | --- |
| Application type | Local desktop (Java Swing) |
| Users | Homeschool teachers and students |
| Persistence | SQLite — `homeschooling.db` |
| Build | Apache Maven 3.9.16 via the included wrapper |
| Language / runtime | Java 21 |
| Testing | JUnit 5 (JUnit Jupiter 5.11.4) |
| Project state | Prototype; original assignment documentation is retained |
| License | Not specified in the repository |

---

<a id="features"></a>

## Features

### Authentication & roles

| | Feature | Implementation |
| --- | --- | --- |
| 🔐 | Registration | Student and teacher self-registration with email validation and a 12–128 character password rule |
| 🔑 | Login / logout | In-memory session tokens; sessions are invalidated on logout and are not persisted |
| 👥 | Role separation | `PENGAJAR` and `SISWA` roles drive navigation and service-level authorization checks |
| 🛡️ | Credential protection | PBKDF2-HMAC-SHA256, 210,000 iterations, 16-byte random salt, 256-bit key, constant-time comparison |
| ✏️ | Account management | Update profile and change password from the profile page |

### Teacher ↔ student connection

| | Feature | Implementation |
| --- | --- | --- |
| 🎟️ | Invitation codes | Teachers generate a random 36-character code valid for 7 days; only its SHA-256 hash is stored |
| 📨 | Connection requests | Students submit a code; the owning teacher sees pending requests with counts |
| ✅ | Approval / rejection | Only the owning teacher can approve or reject; approval creates an `ACTIVE` connection |
| 🔁 | Resubmission | Rejection keeps the invitation active so the student can request again |
| 🚫 | Revocation | Teachers can revoke invitations or end an active connection; learning records are preserved |

### Learning management

| | Feature | Implementation |
| --- | --- | --- |
| 📚 | Subjects & materials | Subject catalog and materials with objectives, content, examples, exercises, and answer keys |
| 📅 | Study schedule | Date, start time, duration, and notes; displayed with Indonesian day names |
| ✔️ | Tasks | Instructions, due dates, completion status, and status history with transactional updates |
| 🎯 | Learning goals | Teacher-set targets with target dates and achievement state |
| 📝 | Evaluations | Scores, maximum scores, dates, and teacher feedback |
| 🔒 | Scoped access | Ownership grants in `learning_access_grants` restrict records to the connected student; students may mark only their own tasks complete |

### Analytics & progress

| | Feature | Implementation |
| --- | --- | --- |
| 📊 | Dashboard | Counts, upcoming schedule and tasks, and a recent-activity feed derived from stored records |
| 📈 | Progress report | Narrative summary plus per-subject task completion and goal achievement figures |
| 📉 | Evaluation trend | Lightweight Swing line chart over dated evaluations with subject and period filters |
| ⏱️ | Study duration | Daily or weekly totals from recorded study sessions, with empty states |
| 🔎 | Live search | `LIKE`-based search over tasks and task history; tables refresh as the user types |

---

<a id="ui-showcase"></a>

## UI Showcase

The interface of the application has been redesigned with an **Apple Liquid Glass-inspired** direction: a deep glass canvas with soft ambient blooms, frosted translucent surfaces, luminous hairline edges, layered soft shadows and a restrained indigo accent.

All screenshots below were captured from the real running application with `tools/UiShowcase.java` against the built-in demo curriculum and demo accounts. They are genuine application windows, not mockups and not old captures.

<table>
  <tr>
    <td align="center">
      <img src="docs/screenshots/login.png" alt="Redesigned login screen" width="400"><br>
      <em>Authentication — glass brand panel and sign in form</em>
    </td>
    <td align="center">
      <img src="docs/screenshots/register.png" alt="Redesigned registration screen" width="400"><br>
      <em>Registration — account creation with role-aware education field</em>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/dashboard.png" alt="Redesigned teacher dashboard" width="400"><br>
      <em>Teacher dashboard — glass stat cards and upcoming activity</em>
    </td>
    <td align="center">
      <img src="docs/screenshots/tasks.png" alt="Redesigned task management screen" width="400"><br>
      <em>Task management — instructions, deadlines, and status</em>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/materials.png" alt="Redesigned learning materials screen" width="400"><br>
      <em>Learning materials — searchable table and detail view</em>
    </td>
    <td align="center">
      <img src="docs/screenshots/study-sessions.png" alt="Redesigned study sessions screen" width="400"><br>
      <em>Study sessions — recorded duration chart and schedule</em>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/goals.png" alt="Redesigned learning goals screen" width="400"><br>
      <em>Learning goals — teacher targets and achievement state</em>
    </td>
    <td align="center">
      <img src="docs/screenshots/evaluation.png" alt="Redesigned evaluation screen" width="400"><br>
      <em>Evaluations — trend chart and scores with period filter</em>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/progress.png" alt="Redesigned progress report screen" width="400"><br>
      <em>Progress — narrative report and per-subject breakdown</em>
    </td>
    <td align="center">
      <img src="docs/screenshots/profile.png" alt="Redesigned profile screen" width="400"><br>
      <em>Profile — account details and password change</em>
    </td>
  </tr>
</table>

<a id="technology-stack"></a>

## Technology Stack

<div align="center">

<p>
  <a href="https://openjdk.org/"><img src="https://skillicons.dev/icons?i=java&amp;theme=dark" alt="Java" width="48" height="48"></a>
  <a href="https://maven.apache.org/"><img src="https://skillicons.dev/icons?i=maven&amp;theme=dark" alt="Apache Maven" width="48" height="48"></a>
  <a href="https://www.sqlite.org/"><img src="https://skillicons.dev/icons?i=sqlite&amp;theme=dark" alt="SQLite" width="48" height="48"></a>
  <a href="https://github.com/FasterXML/jackson-databind"><img src="https://img.shields.io/badge/Jackson-2.18.3-6B6560?logo=json&amp;logoColor=white" alt="Jackson 2.18.3"></a>
  <a href="https://junit.org/junit5/"><img src="https://img.shields.io/badge/JUnit-5.11.4-25A162?logo=junit5&amp;logoColor=white" alt="JUnit 5.11.4"></a>
  <a href="https://git-scm.com/"><img src="https://skillicons.dev/icons?i=git&amp;theme=dark" alt="Git" width="48" height="48"></a>
</p>

</div>

| Technology | Verified version | Role in this project |
| --- | --- | --- |
| [Java](https://openjdk.org/) | 21 | Language and runtime; Swing desktop UI, `java.time`, `java.security` |
| [Apache Maven](https://maven.apache.org/) | Wrapper 3.9.16 | Build, dependencies, test execution, and `exec:java` entry point |
| [SQLite JDBC](https://www.sqlite.org/) | 3.49.1.0 | Embedded relational persistence in a single local database file |
| [Jackson Databind](https://github.com/FasterXML/jackson-databind) | 2.18.3 | One-time migration of legacy JSON records into SQLite |
| [JUnit Jupiter](https://junit.org/junit5/) | 5.11.4 | Unit, service-flow, model, repository, and UI smoke tests |
| [Git / GitHub](https://github.com/zrksyy/Homeschooling_Project) | — | Version control and project hosting |

Only the dependencies declared in `pom.xml` are listed; versions come directly from that file.

---

<a id="architecture"></a>

## Architecture

```mermaid
flowchart TB
    subgraph UI["UI layer - id.edu.homeschool.ui"]
        A["AuthScreen, MainFrame, AppShell and page classes"]
        D["ui.design - Theme, Glass, reusable Swing components"]
        A --- D
    end
    subgraph SVC["Service layer - id.edu.homeschool.service"]
        B["AuthService, ConnectionService, LearningWorkspaceService, LearningService"]
    end
    subgraph DATA["Repository layer - id.edu.homeschool.repository"]
        C["Repository API, SqliteRepository, TaskDao, TaskProgressDao"]
    end
    DB[("SQLite - homeschooling.db")]
    A --> B
    B --> C
    C --> DB
```

| Layer | Responsibility | Representative classes |
| --- | --- | --- |
| Model | Domain entities, enums, validation, and Jackson-compatible records | `UserAccount`, `Siswa`, `Pengajar`, `LearningMaterial`, `LearningTask`, `Evaluation` |
| Repository | CRUD over SQLite with prepared statements; legacy JSON reader and migration | `Repository<T>`, `SqliteRepository<T>`, `JsonRepository<T>`, `ApplicationRepositories`, `JsonToSqliteMigrator` |
| Service | Business rules, session handling, role and grant checks, progress calculations | `AuthService`, `SessionRegistry`, `ConnectionService`, `LearningWorkspaceService`, `DemoDataService` |
| UI | Screens, navigation, forms, tables, and charts driven by the services | `MainFrame`, `AuthScreen`, `AppShell`, `DashboardPage`, `ProgressPage`, `EvaluationTrendChart` |
| Design system | Shared visual tokens and reusable Swing components | `Theme`, `Glass`, `GlassPanel`, `GlassButton`, `DataTable<T>`, `FormDialog`, `AppLogo` |

`Main` wires the repositories and services, seeds demo data when the stores are empty, and opens `MainFrame`. Inside an authenticated session, `AppShell` registers pages and calls `refresh()` on them through `AppShell.Refreshable` whenever the view changes.

---

<a id="database"></a>

## Database

| Aspect | Verified detail |
| --- | --- |
| Database name | `homeschooling.db` |
| Default location | `<user.home>/.homeschooling-learning-system/data/` |
| Initialization | `DatabaseManager` creates 20 tables and 13 indexes with `CREATE TABLE IF NOT EXISTS` on startup |
| Connection settings | `PRAGMA foreign_keys = ON`, `busy_timeout = 5000`, `journal_mode = WAL` on every connection |
| Repository implementation | Generic `SqliteRepository<T>` with prepared statements and `INSERT … ON CONFLICT(id) DO UPDATE`; focused DAOs handle search and task history |
| Migration | `JsonToSqliteMigrator` ("json-v1-to-sqlite") creates a `json-backup-<timestamp>/` copy, imports legacy JSON, then records completion in `app_migrations`; it is idempotent and leaves original files untouched |
| Integrity | `CHECK` constraints on roles, statuses and actions; `UNIQUE` on email, invitation hashes and connection/grant pairs; `ON DELETE CASCADE` / `RESTRICT` foreign keys; indexes on frequently filtered columns |
| Transaction example | `TaskProgressDao.recordCompletion()` inserts a history row and updates `tasks.completed` in one `commit()`/`rollback()` transaction |

```mermaid
erDiagram
    ACCOUNTS ||--o{ TEACHER_INVITATIONS : "creates"
    TEACHER_INVITATIONS ||--o{ TEACHER_CONNECTION_REQUESTS : "used by"
    ACCOUNTS ||--o{ TEACHER_STUDENT_CONNECTIONS : "connected through"
    ACCOUNTS ||--o{ LEARNING_ACCESS_GRANTS : "referenced by"
    TASKS ||--o{ TASK_PROGRESS_HISTORY : "tracked by"
    ACCOUNTS ||--o{ TASK_PROGRESS_HISTORY : "recorded by"

    ACCOUNTS {
        TEXT id PK
        TEXT email UK
        TEXT password_hash
        TEXT role
        TEXT status
    }
    TEACHER_INVITATIONS {
        TEXT id PK
        TEXT teacher_account_id FK
        TEXT code_hash UK
        TEXT status
        TEXT expires_at
    }
    TEACHER_CONNECTION_REQUESTS {
        TEXT id PK
        TEXT student_account_id FK
        TEXT teacher_account_id FK
        TEXT invitation_id FK
        TEXT status
    }
    TEACHER_STUDENT_CONNECTIONS {
        TEXT id PK
        TEXT student_account_id FK
        TEXT teacher_account_id FK
        TEXT status
    }
    LEARNING_ACCESS_GRANTS {
        TEXT id PK
        TEXT resource_type
        TEXT resource_id
        TEXT teacher_account_id FK
        TEXT student_account_id FK
    }
    TASKS {
        TEXT id PK
        TEXT subject_id
        TEXT title
        INTEGER completed
    }
    TASK_PROGRESS_HISTORY {
        TEXT id PK
        TEXT task_id FK
        TEXT student_account_id FK
        TEXT action
        TEXT recorded_at
    }
```

The diagram shows the foreign keys that are actually declared in the schema. The older learning tables (`materials`, `study_sessions`, `tasks`, `evaluations`, `goals`) store `subject_id` and are indexed, but do not declare a SQL foreign key; subject integrity and record visibility are enforced in the service layer. Demo markers live in `demo_accounts`, `demo_resources`, `seeded_students`, and `seeded_teachers`.

---

<a id="installation"></a>

## Installation

### Prerequisites

- JDK 21 (the compiler source/target level declared in `pom.xml`)
- No separate Maven installation required: `mvnw` / `mvnw.cmd` and `.mvn/wrapper/maven-wrapper.properties` are included and download Maven 3.9.16
- A graphical desktop environment for the Swing UI
- Optional: NetBeans with Maven support

### Build, test, and run

Windows (PowerShell):

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd exec:java
```

macOS / Linux:

```bash
./mvnw clean test
./mvnw exec:java
```

If Maven 3.9+ is already installed, `mvn clean test` and `mvn exec:java` are equivalent. The configured main class is `id.edu.homeschool.Main`.

### NetBeans

1. Choose **File > Open Project** and select the folder containing `pom.xml`.
2. Let NetBeans load the Maven project and its dependencies.
3. If needed, set the Java platform to JDK 21 under **Project Properties > Build > Compile**.
4. Run the project with `id.edu.homeschool.Main` as the main class.

On first launch, the application creates the data directory and seeds demo content. Demo credentials are shown on the login screen. The original JSON files, if present, are backed up before migration; keep that backup when removing or restoring the database.

---

<a id="testing"></a>

## Testing

The suite uses **JUnit Jupiter 5.11.4** with **Maven Surefire 3.5.4**. The source defines **22 test classes and 86 `@Test` methods**.

| Area | What is covered |
| --- | --- |
| Models | Validation, percentage calculation, polymorphic status labels, role contracts |
| Repositories | SQLite persistence across reopen, migration markers, malformed-JSON safety, generic JSON CRUD |
| Authentication | Registration, login/logout, hashing, duplicate email, weak passwords, disabled accounts, profile and password changes |
| Connections | Invitation hashing and expiry, request/approval flows, rejection and resubmission, role and ownership checks |
| Learning workspace | Teacher create/edit/delete, student visibility and grants, legacy-record isolation, progress reports, activity feed |
| Live search | SQL `LIKE` search over tasks and history, empty-keyword behavior, rollback on failed updates, typing-driven UI filtering |
| UI and charts | Shell menus and role-filtered pages, table refresh, trend/duration aggregation, task and goal summaries |

Run the suite with `./mvnw clean test` (macOS/Linux) or `.\mvnw.cmd clean test` (Windows).

The redesign of the design system was verified with a full-suite run on JDK 21: **86 tests run, 0 failures, 0 errors, 0 skipped — `BUILD SUCCESS`**.

---

<a id="oop-concepts"></a>

## OOP Concepts

| Concept | Implementation in this project |
| --- | --- |
| Encapsulation | `UserAccount` and `Pengguna` keep fields private and validate email, status, role, and password-hash format in setters; `Evaluation` validates score and maximum as a pair |
| Inheritance | `Siswa` and `Pengajar` extend the abstract `Pengguna`; `LearningTask` and `LearningGoal` extend the abstract `LearningItem`; pages extend `LearningTablePage<T>` |
| Polymorphism | `getRoleLabel()` is implemented differently by `Siswa` and `Pengajar`; `getStatusLabel()` differs between tasks and goals; pages implement `AppShell.Refreshable.refresh()` so the shell updates them uniformly |
| Abstraction | Services depend on the `Repository<T>` interface (`SqliteRepository<T>` and the legacy `JsonRepository<T>` implement it); `DataTable<T>` accepts loaders and mappers without knowing where data comes from |

Authorization is explicit rather than implicit: `ConnectionService` and `LearningWorkspaceService` resolve the active account from a `SessionRegistry` token and verify role, `ACTIVE` connection, and ownership grant before mutating records.

---

<a id="limitations"></a>

## Limitations

- Local desktop prototype only: no server, remote access, or cross-device synchronization.
- Sessions live in memory and disappear when the application closes.
- SQLite and legacy JSON files are not encrypted; there is no extra filesystem access control beyond the operating system.
- Teacher registration is self-service; there is no identity verification or administrator approval.
- Legacy records without a learning access grant stay invisible and are not migrated automatically.
- The glass effect is painted with translucent layers and gradients; Swing does not provide a reliable backdrop blur.
- No installer is provided, and a JDK 21 plus a graphical environment are required to build and run.
- No license file is present in the repository, so reuse terms are not specified.

### Future improvements

- Replace the painted gradient approximation of the frost with a real backdrop blur when the platform supports it.
- Add a runtime light/dark theme switch instead of the `-Dhomelearn.theme=light` launch flag only.
- Add installer packages and update checks.
- Add encrypted storage for sessions and the local database.

---

<a id="project-information"></a>

## Project Information

| Item | Value |
| --- | --- |
| Repository | [zrksyy/Homeschooling_Project](https://github.com/zrksyy/Homeschooling_Project) |
| Owner | [zrksyy](https://github.com/zrksyy) |
| Primary language | Java |
| Default branch | `main` |
| License | Not specified |
| Documentation | Original Indonesian notes are retained in `DOKUMENTASI_PENJELASAN_PROYEK_UTS.md`, `LAPORAN_LIVE_SEARCH_DAN_RIWAYAT_TUGAS.md`, and `UTS-CLASS-GUIDE.md` |
| Screenshot generator | `tools/UiShowcase.java` |

---

<div align="center">

<p><strong>HOMESCHOOLING</strong> — Organize Learning. Track Progress. Grow Together.</p>

<p><a href="#top">Back to top ↑</a></p>

</div>
