<!--
### Sync Impact Report
- **Version Change**: 1.0.0 -> 1.1.0
- **Modified Principles**: Added Principle VI (AI Bridge & Agentic Interoperability Standard)
- **Added Sections**: Principle VI - AI Bridge & Agentic Interoperability Standard
- **Removed Sections**: None
- **Follow-up TODOs**: None
-->

# TroLyGiaoVien Constitution

## Core Principles

### I. 100% Offline-First & Data Privacy
The application MUST operate 100% offline without requiring external backend servers, cloud user accounts, or internet connectivity for core functions. All user data, student records, grades, and teaching schedules MUST remain stored locally on device using Room SQLite. Backup and restore functionality MUST operate via single-file import/export. No ads, tracking, or license validation checks are permitted.

### II. Declarative UI & Material 3 Purple Theme
All UI components MUST be constructed using Jetpack Compose with Material 3 design primitives and guidelines. The primary brand accent color MUST be `#6A3DE8` (Purple). Component state MUST flow unidirectionally using StateFlow from ViewModels to Compose screens. Standard 2D flat/duotone icons provided in `icons/` MUST be integrated across tabs and menu items.

### III. Elementary Education TT27 Compliance
The grading and evaluation system MUST strictly follow Ministry of Education and Training Circular 27/2020/TT-BGDĐT for elementary school teachers. Evaluation periods are structured across 4 terms (`GK1`, `HK1`, `GK2`, `CN`). Standard grading metrics MUST include Periodic Test Scores (KTĐK), Subject & Educational Activity evaluations (`T` - Hoàn thành tốt, `H` - Hoàn thành, `C` - Chưa hoàn thành), and Qualities & Competencies evaluations (`T` - Tốt, `Đ` - Đạt, `C` - Cần cố gắng).

### IV. Clean Architecture & Unidirectional Data Flow
The codebase MUST follow MVVM / Clean Architecture principles, enforcing clear boundaries between UI (Compose screens & ViewModels), Domain (Use Cases / Repositories), and Data (Room DAOs, Entities, DataSources). Repositories MUST return Kotlin `Flow` or `suspend` functions. UI states MUST be represented as immutable Kotlin data classes.

### V. Reliability, Lock-Screen & AppWidget Integration
The application MUST maintain 60fps scrolling performance with zero main-thread blocking or ANRs. Key daily features MUST support quick access via Glance AppWidgets (Today's Schedule & Upcoming Tasks) and lock-screen/system notification alerts for class entry, attendance reminders, and schedule updates.

### VI. AI Bridge & Agentic Interoperability Standard (NON-NEGOTIABLE)
Every project and domain module MUST expose a dedicated, standardized **AI Bridge Interface** (`AiBridgeProvider` / AppFunctions / Tool Schema) allowing AI assistants, LLMs, and on-device agentic workflows to query app context (e.g. teaching schedule, student attendance, TT27 grade summary) and execute validated actions (e.g. mark attendance, add task note, calculate grades) programmatically without breaking domain rules.

## Technical Architecture & Stack Standards

- **Language**: Kotlin 1.9+ with Coroutines & Flow.
- **UI Framework**: Jetpack Compose with Material 3 (`androidx.compose.material3`), Navigation 3.
- **Database**: Room SQLite with KSP annotation processing and automated migration support.
- **Dependency Injection**: Hilt (`com.google.dagger:hilt-android`).
- **AI & Automation**: AI Bridge Provider API (`com.trolygiaovien.ai.AiBridge`).
- **Background Tasks & Widgets**: WorkManager & Jetpack Glance AppWidget (`androidx.glance`).
- **Minimum SDK**: API 29 (Android 10.0) | **Target SDK**: API 35.

## Quality & Testing Standards

- **Unit Testing**: JUnit 5 / MockK / Turbine for testing ViewModels, Repositories, and TT27 calculation logic.
- **UI & Integration Testing**: Compose Test Rule for key screens (Attendance, Grading, Schedule).
- **AI Bridge Validation**: All AI tool schema calls MUST be covered by integration tests.
- **Zero Warnings**: Production code MUST compile with zero compiler warnings and strict linting compliance.

## Governance

- This Constitution governs all technical architecture, feature development, and coding guidelines for the `TroLyGiaoVien` project and future derived projects.
- Amendments require version incrementing according to Semantic Versioning rules (MAJOR for breaking architectural changes, MINOR for new principles or core policies, PATCH for minor wording adjustments).
- All implementation tasks, specifications, AI integrations, and code contributions MUST adhere strictly to these principles.

**Version**: 1.1.0 | **Ratified**: 2025-03-30 | **Last Amended**: 2025-03-30
