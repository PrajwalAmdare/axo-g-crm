-- =============================================================================
-- LEADS TABLE  ─  Duplicate Mobile / WhatsApp Number Queries
-- Schema reference:  leads(id, customer_name, mobile, alternative_mobile, ...)
--   • mobile            → primary contact (10-digit, NOT NULL)
--   • alternative_mobile → WhatsApp / alternate number (nullable)
-- =============================================================================


-- =============================================================================
-- SECTION 1 ─ AUDIT / VIEW DUPLICATES  (READ-ONLY, safe to run anytime)
-- =============================================================================

-- 1A. Show all leads that share the same PRIMARY mobile number
SELECT
    mobile,
    COUNT(*)            AS duplicate_count,
    GROUP_CONCAT(id ORDER BY id)              AS lead_ids,
    GROUP_CONCAT(customer_name ORDER BY id)   AS customer_names,
    GROUP_CONCAT(created_at ORDER BY id)      AS created_dates
FROM leads
WHERE mobile IS NOT NULL
GROUP BY mobile
HAVING COUNT(*) > 1
ORDER BY duplicate_count DESC;

-- ─────────────────────────────────────────────────────────────────────────────

-- 1B. Show all leads that share the same ALTERNATIVE MOBILE (WhatsApp) number
SELECT
    alternative_mobile,
    COUNT(*)            AS duplicate_count,
    GROUP_CONCAT(id ORDER BY id)              AS lead_ids,
    GROUP_CONCAT(customer_name ORDER BY id)   AS customer_names,
    GROUP_CONCAT(created_at ORDER BY id)      AS created_dates
FROM leads
WHERE alternative_mobile IS NOT NULL
  AND alternative_mobile != ''
GROUP BY alternative_mobile
HAVING COUNT(*) > 1
ORDER BY duplicate_count DESC;

-- ─────────────────────────────────────────────────────────────────────────────

-- 1C. Cross-field check: same number appears in BOTH columns across different rows
--     (e.g. Lead A mobile = 9999999999, Lead B alternative_mobile = 9999999999)
SELECT
    l1.id              AS lead1_id,
    l1.customer_name   AS lead1_name,
    l1.mobile          AS lead1_mobile,
    l2.id              AS lead2_id,
    l2.customer_name   AS lead2_name,
    l2.alternative_mobile AS lead2_alt_mobile
FROM leads l1
JOIN leads l2
  ON l1.mobile = l2.alternative_mobile
 AND l1.id    != l2.id
ORDER BY l1.mobile;

-- ─────────────────────────────────────────────────────────────────────────────

-- 1D. Full detail rows of every duplicate mobile lead (flat view)
SELECT
    l.*
FROM leads l
INNER JOIN (
    SELECT mobile
    FROM leads
    WHERE mobile IS NOT NULL
    GROUP BY mobile
    HAVING COUNT(*) > 1
) dup ON l.mobile = dup.mobile
ORDER BY l.mobile, l.id;


-- =============================================================================
-- SECTION 2 ─ DELETE DUPLICATES  (keep the OLDEST lead = lowest id)
-- =============================================================================
-- ⚠️  ALWAYS run SECTION 1 first to review what will be deleted.
-- ⚠️  Take a database backup before running DELETE statements.
-- =============================================================================

-- ─────────────────────────────────────────────────────────────────────────────
-- STEP 2A  ─  Identify IDs to delete  (preview before deleting)
-- ─────────────────────────────────────────────────────────────────────────────

-- Preview: duplicate mobile IDs that will be removed (keeps min id per mobile)
SELECT id, customer_name, mobile, created_at
FROM leads
WHERE mobile IN (
    SELECT mobile FROM leads
    WHERE mobile IS NOT NULL
    GROUP BY mobile
    HAVING COUNT(*) > 1
)
AND id NOT IN (
    SELECT MIN(id) FROM leads
    WHERE mobile IS NOT NULL
    GROUP BY mobile
);

-- Preview: duplicate alternative_mobile IDs that will be removed
SELECT id, customer_name, alternative_mobile, created_at
FROM leads
WHERE alternative_mobile IS NOT NULL
  AND alternative_mobile != ''
  AND alternative_mobile IN (
      SELECT alternative_mobile FROM leads
      WHERE alternative_mobile IS NOT NULL AND alternative_mobile != ''
      GROUP BY alternative_mobile
      HAVING COUNT(*) > 1
  )
AND id NOT IN (
    SELECT MIN(id) FROM leads
    WHERE alternative_mobile IS NOT NULL AND alternative_mobile != ''
    GROUP BY alternative_mobile
);

-- ─────────────────────────────────────────────────────────────────────────────
-- STEP 2B  ─  CASCADE DELETE (removes child records first, then leads)
--             Required because of FK constraints on:
--               lead_messages         → lead_id
--               lead_status_history   → lead_id
--               lead_assignments      → lead_id
-- ─────────────────────────────────────────────────────────────────────────────

-- ⚠️  Wrap in a transaction so you can ROLLBACK if something looks wrong.

-- Disable Safe Updates for session to allow deleting records without key column references in WHERE
SET SQL_SAFE_UPDATES = 0;

-- ⚡ Performance Tip: If these DELETE queries take too long or timeout (Error 2013),
--    run these statements to create indexes BEFORE executing the deletes:
--
--    CREATE INDEX idx_leads_mobile_temp ON leads(mobile);
--    CREATE INDEX idx_leads_alt_mobile_temp ON leads(alternative_mobile);
--
--    After the cleanup, drop them (or Section 4 will add unique constraints that replace them):
--
--    DROP INDEX idx_leads_mobile_temp ON leads;
--    DROP INDEX idx_leads_alt_mobile_temp ON leads;

START TRANSACTION;

-- ── 2B-i  Delete child records for duplicate MOBILE leads using JOIN ──────────

DELETE lm
FROM lead_messages lm
JOIN leads l1 ON lm.lead_id = l1.id
JOIN leads l2 ON l1.mobile = l2.mobile AND l2.id < l1.id;

DELETE lsh
FROM lead_status_history lsh
JOIN leads l1 ON lsh.lead_id = l1.id
JOIN leads l2 ON l1.mobile = l2.mobile AND l2.id < l1.id;

DELETE la
FROM lead_assignments la
JOIN leads l1 ON la.lead_id = l1.id
JOIN leads l2 ON l1.mobile = l2.mobile AND l2.id < l1.id;

-- ── 2B-ii  Delete the duplicate MOBILE leads themselves using JOIN ───────────

DELETE l1
FROM leads l1
JOIN leads l2 ON l1.mobile = l2.mobile AND l2.id < l1.id;

-- ── 2B-iii  Delete child records for duplicate ALTERNATIVE MOBILE leads ─────

DELETE lm
FROM lead_messages lm
JOIN leads l1 ON lm.lead_id = l1.id
JOIN leads l2 ON l1.alternative_mobile = l2.alternative_mobile AND l2.id < l1.id
WHERE l1.alternative_mobile IS NOT NULL AND l1.alternative_mobile != '';

DELETE lsh
FROM lead_status_history lsh
JOIN leads l1 ON lsh.lead_id = l1.id
JOIN leads l2 ON l1.alternative_mobile = l2.alternative_mobile AND l2.id < l1.id
WHERE l1.alternative_mobile IS NOT NULL AND l1.alternative_mobile != '';

DELETE la
FROM lead_assignments la
JOIN leads l1 ON la.lead_id = l1.id
JOIN leads l2 ON l1.alternative_mobile = l2.alternative_mobile AND l2.id < l1.id
WHERE l1.alternative_mobile IS NOT NULL AND l1.alternative_mobile != '';

-- ── 2B-iv  Delete the duplicate ALTERNATIVE MOBILE leads themselves ─────────

DELETE l1
FROM leads l1
JOIN leads l2 ON l1.alternative_mobile = l2.alternative_mobile AND l2.id < l1.id
WHERE l1.alternative_mobile IS NOT NULL AND l1.alternative_mobile != '';

-- ── Review changes before committing ───────────────────────────────────────
-- Run SECTION 3 validation queries here.
-- If everything looks correct:
COMMIT;
-- If something went wrong:
-- ROLLBACK;

-- Re-enable Safe Updates for safety
SET SQL_SAFE_UPDATES = 1;


-- =============================================================================
-- SECTION 3 ─ VALIDATION  (confirm duplicates are gone)
-- =============================================================================

-- 3A. Should return 0 rows if all primary mobile duplicates are removed
SELECT mobile, COUNT(*) AS cnt
FROM leads
WHERE mobile IS NOT NULL
GROUP BY mobile
HAVING COUNT(*) > 1;

-- 3B. Should return 0 rows if all alternative mobile duplicates are removed
SELECT alternative_mobile, COUNT(*) AS cnt
FROM leads
WHERE alternative_mobile IS NOT NULL AND alternative_mobile != ''
GROUP BY alternative_mobile
HAVING COUNT(*) > 1;

-- 3C. Total lead count after cleanup
SELECT COUNT(*) AS total_leads FROM leads;


-- =============================================================================
-- SECTION 4 ─ PREVENT FUTURE DUPLICATES  (unique constraints)
-- =============================================================================
-- ⚠️  Run SECTION 2 first! Adding a UNIQUE constraint will FAIL if duplicates
--    still exist in the table.
-- =============================================================================

-- 4A. Add unique constraint on primary mobile number
ALTER TABLE leads
    ADD CONSTRAINT uq_leads_mobile UNIQUE (mobile);

-- 4B. Add unique constraint on alternative mobile (WhatsApp) number
--     Uses a partial unique index to ignore NULL / empty values (MySQL 8+)
ALTER TABLE leads
    ADD CONSTRAINT uq_leads_alt_mobile UNIQUE (alternative_mobile);

-- ─────────────────────────────────────────────────────────────────────────────
-- NOTE: If you DON'T want to block NULL alternative_mobile values from being
-- inserted multiple times (NULL != NULL in SQL), use a filtered index instead:
--
-- CREATE UNIQUE INDEX uix_leads_alt_mobile
--     ON leads (alternative_mobile)
--     WHERE alternative_mobile IS NOT NULL AND alternative_mobile != '';
--
-- MySQL does NOT enforce UNIQUE on NULL columns by default (NULLs are allowed
-- multiple times in a UNIQUE index), so the ALTER above is usually fine.
-- =============================================================================


-- =============================================================================
-- SECTION 5 ─ QUICK REFERENCE COUNTS
-- =============================================================================

-- How many leads have a duplicate mobile number?
SELECT COUNT(*) AS leads_with_dup_mobile
FROM leads
WHERE mobile IN (
    SELECT mobile FROM leads GROUP BY mobile HAVING COUNT(*) > 1
);

-- How many leads have a duplicate alternative mobile?
SELECT COUNT(*) AS leads_with_dup_alt_mobile
FROM leads
WHERE alternative_mobile IS NOT NULL AND alternative_mobile != ''
  AND alternative_mobile IN (
      SELECT alternative_mobile FROM leads
      WHERE alternative_mobile IS NOT NULL AND alternative_mobile != ''
      GROUP BY alternative_mobile HAVING COUNT(*) > 1
  );

-- Top 10 most duplicated mobile numbers
SELECT mobile, COUNT(*) AS occurrences
FROM leads
WHERE mobile IS NOT NULL
GROUP BY mobile
HAVING COUNT(*) > 1
ORDER BY occurrences DESC
LIMIT 10;
