-- ============================================================================
-- Migration: Add warning_level column to contractors table
-- AXO-G Construction Leads Platform
-- ============================================================================

ALTER TABLE `contractors` 
ADD COLUMN `warning_level` INT NOT NULL DEFAULT 0 COMMENT 'Contractor warning level: 0 = none/cleared, 1, 2, 3';

-- Index for querying or filtering by warning_level
CREATE INDEX `idx_contractors_warning_level` ON `contractors` (`warning_level`);
