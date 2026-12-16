-- ============================================================
-- Table: event_records (Domain Event Store)
-- Description: Stores all domain events for Event Sourcing.
-- ============================================================
DROP TABLE IF EXISTS `event_records`;
CREATE TABLE `event_records` (
  `id` bigint(20) NOT NULL COMMENT 'Primary Key (Snowflake ID)',
  `aggregate_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Aggregate Root Type',
  `aggregate_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Aggregate Root ID',
  `version` INTEGER NOT NULL COMMENT 'Event Version Number',
  `event_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Unique Event ID',
  `event_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Event Type/Class Name',
  `event_data` JSON DEFAULT NULL COMMENT 'Event Payload (JSON format)',
  `occurred_on` datetime NOT NULL COMMENT 'Time when the event occurred in business',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Record creation time',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_event_id` (`event_id`),
  -- Concurrency Control: Ensure version increments strictly per aggregate
  UNIQUE KEY `uk_aggregate_version` (aggregate_type, aggregate_id, version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Domain Event Store Table';

-- ============================================================
-- Table: snapshot_records (Aggregate Snapshot Store Table)
-- Description: Stores all aggregate snapshot for Event Sourcing.
-- ============================================================
DROP TABLE IF EXISTS `snapshot_records`;
CREATE TABLE `snapshot_records` (
  `id` bigint(20) NOT NULL COMMENT 'Primary Key (Snowflake ID)',
  `aggregate_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Aggregate Root Type',
  `aggregate_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Aggregate Root ID',
  `version` INTEGER NOT NULL DEFAULT 0 COMMENT 'Snapshot Version Number',
  `snapshot_data` JSON DEFAULT NULL COMMENT 'Snapshot Payload (JSON format)',
  `occurred_on` datetime NOT NULL COMMENT 'Time when the snapshot occurred in business',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Record creation time',
  PRIMARY KEY (`id`),
  INDEX `idx_aggregate_version` (`aggregate_type`, `aggregate_id`, `version`),
  INDEX `idx_occurred_onn` (`occurred_on`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Aggregate Snapshot Store Table';

-- ============================================================
-- Table: outbox_messages (Transactional Outbox)
-- Description: Ensures reliable event delivery (Eventual Consistency).
-- ============================================================
DROP TABLE IF EXISTS `outbox_messages`;
CREATE TABLE `outbox_messages` (
  `id` bigint(20) NOT NULL COMMENT 'Primary Key (Snowflake ID)',
  `aggregate_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Aggregate Root Type',
  `aggregate_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Aggregate Root ID',
  `version` INTEGER NOT NULL DEFAULT 0 COMMENT 'Event Version Number',
  `event_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Unique Event ID',
  `event_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Event Type/Class Name',
  `event_data` JSON DEFAULT NULL COMMENT 'Event Payload (JSON format)',
  `occurred_on` datetime NOT NULL COMMENT 'Time when the event occurred in business',
  `is_remote` char(1) NOT NULL DEFAULT 0 COMMENT 'Event source flag: 1=from remote, 0=from local service (used to prevent event loopback)',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Message Status: PENDING, PROCESSING, FAILED, PROCESSED',
  `retry_count` INTEGER NOT NULL DEFAULT 0 COMMENT 'Number of retry attempts',
  `last_error` TEXT DEFAULT NULL COMMENT 'Last error stack/message if failed',
  `scheduled_after` datetime NULL COMMENT 'Next scheduled retry time (Backoff)',
  `processed_at` datetime NULL COMMENT 'Time when successfully processed',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Record creation time',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update time',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_event_id` (`event_id`),
  -- Index for efficient polling of pending and retryable messages
  INDEX `idx_status_scheduled` (`status`, `scheduled_after`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Transactional Outbox Table';