# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

MensaApp is a client-server Java desktop application for university cafeteria management. See `plans/0-Requirements.md` for personas and user stories, and `plans/1-Architektur.md` for architecture decisions. Both files should be maintained continuously.

## Build Commands

Git commands require sandbox bypass (`dangerouslyDisableSandbox: true`).

```bash
./gradlew build          # Build the project
./gradlew test           # Run all tests
./gradlew test --tests "FullyQualifiedClassName"  # Run single test class
./gradlew test --tests "ClassName.methodName"     # Run single test method
./gradlew run            # Run the application
./gradlew check          # Run all checks including linting
./gradlew spotlessApply  # Auto-format all Java files (Google Java Format)
./gradlew spotlessCheck  # Verify formatting without modifying files
```

## Development Workflow

### Before Implementation

1. Identify domain entities and their relationships
2. Describe core processes and state transitions
3. For client-server features: document JSON message schemas in the plan
4. Write interfaces defining contracts
5. Write tests specifying expected behavior
6. Then implement

### Consistency Checks

After completing any plan, verify:
- Domain model consistency (no conflicting definitions)
- No ambiguous terminology
- All edge cases addressed
- Clear state ownership (client vs server)

### Code Quality

- Use clear names that match domain terminology
- Use package structure and visibility to disambiguate, not verbose class names
- Prefer immutable data structures for domain objects without mutable state
- Add classes/records freely to model the domain correctly
- Respect Law of Demeter: distinguish between data structures and behavior-rich classes
- Use dependency injection to decouple unrelated concepts

## Architecture

The application follows **Onion Architecture** (also known as Clean Architecture):

```
┌─────────────────────────────────────────┐
│              UI / Infrastructure        │  ← Outermost: Swing, Network, Persistence
├─────────────────────────────────────────┤
│              Application Services       │  ← Use cases, orchestration
├─────────────────────────────────────────┤
│              Domain Services            │  ← Business logic
├─────────────────────────────────────────┤
│              Domain Model               │  ← Innermost: Entities, Value Objects
└─────────────────────────────────────────┘
```

**Key principles:**
- Dependencies point inward (outer layers depend on inner, never the reverse)
- Domain model has no dependencies on frameworks or infrastructure
- Use interfaces at layer boundaries for dependency inversion
- Infrastructure concerns (database, network, UI) are in the outermost layer

**Package structure:**
```
org.mensa/
├── domain/          # Domain model (entities, value objects) - no dependencies
├── application/     # Application services (use cases) - depends on domain
├── infrastructure/  # External concerns - depends on application interfaces
│   ├── persistence/ # Repository implementations
│   ├── network/     # Client-server communication
│   └── ui/          # Swing GUI
```

## Incremental Development

Implement features in small, incremental steps where each step provides useful functionality:

1. **Start with domain model** - entities and value objects first
2. **Add business logic** - services that operate on domain objects
3. **Simple output first** - console or minimal UI before complex GUI
4. **Defer infrastructure** - add network, persistence, complex UI later
5. **Each step must work** - no "scaffolding" that requires future steps

Do not build infrastructure (JSON serialization, network protocols) until the core domain logic works standalone.

## Project Structure

```
plans/                    # Feature plans and requirements
plans/0-Requirements.md   # Personas and user stories
plans/1-Architektur.md    # Architecture decisions
plans/ADRs/               # Architecture Decision Records
```

New feature plans go in `plans/` with numbered prefixes (e.g., `plans/02-basic-gui.md`).

## Language

Requirements and documentation are in German. Code identifiers and comments in English.
