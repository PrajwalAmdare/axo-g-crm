-- ============================================================================
-- Migration: Add is_lazy column to contractors table
-- AXO-G Construction Leads Platform
-- ============================================================================

ALTER TABLE `contractors` 
ADD COLUMN `is_lazy` TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'Flag indicating if contractor has a lazy profile (1 = true, 0 = false)';

-- Sync existing contractors with status LAZY_PROFILE to is_lazy = 1
UPDATE `contractors` 
SET `is_lazy` = 1 
WHERE `status` = 'LAZY_PROFILE';

-- Index for optimized filtering and sorting in assignment and contractor queries
CREATE INDEX `idx_contractors_is_lazy` ON `contractors` (`is_lazy`);
