# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Planned
- Event upgrader / schema evolution support
- More MQ adapters
- Projection checkpoint and replay assistance

## [0.1.1] - 2026-12-24

### Added
- Configurable duplicate outbox strategy: `IGNORE` / `THROW`.
- `DuplicateOutboxEventException` with eventId context.
- Extensible `OutboxRetryPolicy` abstraction with default exponential backoff implementation.
- Retry policy configuration: initial delay, max delay, max exponent.
- Grouped `OutboxProperties` into `Batch`, `Retry`, and `Scheduler` sections.

### Changed
- `markAsFailed` now receives an absolute next-retry time calculated by the service layer.
- Improved optimistic concurrency and duplicate outbox exception context.
- Updated README module names, dependency coordinates, and usage notes.

### Fixed
- Prevented duplicate outbox insert from failing the whole batch under `IGNORE` strategy by falling back to per-message handling.
- Corrected aggregate ID initialization before `registerEvent` in the demo.

## [0.1.0] - 2026-12-16

### Added
- Initial open-source release.
- DDD tactical building blocks: aggregate root, domain event, event metadata, snapshot.
- Event sourcing repository and MyBatis event store.
- Transactional outbox with state machine, retry, and alert event.
- Local and remote event publishing with remote event loop prevention.
- Redis/DB dual-track snapshot support.
- RocketMQ producer/consumer integration.
- Spring Boot starter auto-configuration.