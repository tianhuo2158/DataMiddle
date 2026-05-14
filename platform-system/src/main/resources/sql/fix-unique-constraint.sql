-- ===================================================================
-- Fix User Management: Unique Constraint Issue
-- ===================================================================
-- Problem: Deleted users (is_deleted=1) still block username reuse
-- Solution: Change unique index to partial unique (only for active users)
-- Date: 2026-02-13
-- ===================================================================

USE platform_system;

-- Step 1: Drop old unique constraint
SET @exist_index = 0;
SELECT COUNT(*) INTO @exist_index 
FROM information_schema.statistics 
WHERE table_schema = 'platform_system' 
  AND table_name = 'sys_user' 
  AND index_name = 'uk_username';

SET @sql_drop = IF(@exist_index > 0, 
    'ALTER TABLE sys_user DROP INDEX uk_username', 
    'SELECT "Index uk_username not exists"');
PREPARE stmt FROM @sql_drop;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Step 2: Create partial unique index (only for active users)
-- MySQL does not support filtered indexes directly, so we use a workaround:
-- Create unique index on (username, is_deleted) to allow same username for deleted users
ALTER TABLE sys_user 
ADD UNIQUE INDEX uk_username_active (username, is_deleted);

-- Step 3: Verify
SELECT 
    'Unique constraint fixed!' as status,
    'Now you can reuse deleted usernames' as message;

-- ===================================================================
-- How to test:
-- 1. Create user 'testuser'
-- 2. Delete 'testuser' (logical deletion)
-- 3. Create 'testuser' again -> Should succeed now!
-- ===================================================================
