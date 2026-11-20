-- ============================================================================
-- Migration: Profile Edit Approval Flow & Profile History
-- AXO-G Construction Leads Platform
-- ============================================================================

-- Table: profile_edit_request
CREATE TABLE IF NOT EXISTS `profile_edit_request` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `contractor_id` BIGINT NOT NULL,
    `old_data` LONGTEXT NOT NULL COMMENT 'JSON snapshot of previous contractor fields',
    `new_data` LONGTEXT NOT NULL COMMENT 'JSON snapshot of proposed new contractor fields',
    `status` VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, APPROVED, REJECTED',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `reviewed_by` VARCHAR(255) NULL,
    `reviewed_at` DATETIME NULL,
    `rejection_reason` TEXT NULL,
    CONSTRAINT `fk_per_contractor` FOREIGN KEY (`contractor_id`) REFERENCES `contractors` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX `idx_per_contractor_id` ON `profile_edit_request` (`contractor_id`);
CREATE INDEX `idx_per_status` ON `profile_edit_request` (`status`);

-- Table: profile_history
CREATE TABLE IF NOT EXISTS `profile_history` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `contractor_id` BIGINT NOT NULL,
    `profile_edit_request_id` BIGINT NULL,
    `profile_snapshot` LONGTEXT NOT NULL COMMENT 'JSON snapshot of profile at time of approval',
    `changed_by` VARCHAR(255) NOT NULL COMMENT 'Admin username who approved the edit',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_ph_contractor` FOREIGN KEY (`contractor_id`) REFERENCES `contractors` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_ph_request` FOREIGN KEY (`profile_edit_request_id`) REFERENCES `profile_edit_request` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX `idx_ph_contractor_id` ON `profile_history` (`contractor_id`);
CREATE INDEX `idx_ph_created_at` ON `profile_history` (`created_at`);
