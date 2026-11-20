-- ============================================================================
-- Migration: V1_5 - Normalize "Pune District" values to "Pune" across all tables
-- AXO-G Construction Leads Platform
-- ============================================================================

-- 1. Contractors table
-- Normalize district
UPDATE contractors 
SET district = 'Pune' 
WHERE district = 'Pune District' 
   OR district LIKE '%Pune District%'
   OR district = 'District Pune';

-- Normalize service_districts
UPDATE contractors 
SET service_districts = REPLACE(service_districts, 'Pune District', 'Pune') 
WHERE service_districts LIKE '%Pune District%';

UPDATE contractors 
SET service_districts = REPLACE(service_districts, 'District Pune', 'Pune') 
WHERE service_districts LIKE '%District Pune%';

UPDATE contractors 
SET service_districts = 'Pune' 
WHERE service_districts = 'Pune,Pune';

-- Normalize home_address
UPDATE contractors 
SET home_address = REPLACE(home_address, 'Pune District', 'Pune') 
WHERE home_address LIKE '%Pune District%';

UPDATE contractors 
SET home_address = REPLACE(home_address, 'Pune, Pune', 'Pune') 
WHERE home_address LIKE '%Pune, Pune%';

UPDATE contractors 
SET home_address = 'Pune' 
WHERE home_address IN ('Pune, Pune', 'Pune, Pune District', 'Pune District, Pune', 'Pune District');

-- Normalize office_address
UPDATE contractors 
SET office_address = REPLACE(office_address, 'Pune District', 'Pune') 
WHERE office_address LIKE '%Pune District%';

UPDATE contractors 
SET office_address = REPLACE(office_address, 'Pune, Pune', 'Pune') 
WHERE office_address LIKE '%Pune, Pune%';

UPDATE contractors 
SET office_address = 'Pune' 
WHERE office_address IN ('Pune, Pune', 'Pune, Pune District', 'Pune District, Pune', 'Pune District');

-- Normalize area
UPDATE contractors 
SET area = REPLACE(area, 'Pune District', 'Pune') 
WHERE area LIKE '%Pune District%';

UPDATE contractors 
SET area = REPLACE(area, 'Pune, Pune', 'Pune') 
WHERE area LIKE '%Pune, Pune%';

UPDATE contractors 
SET area = 'Pune' 
WHERE area IN ('Pune, Pune', 'Pune, Pune District', 'Pune District, Pune', 'Pune District');

-- 2. Leads table
-- Normalize district
UPDATE leads 
SET district = 'Pune' 
WHERE district = 'Pune District' 
   OR district LIKE '%Pune District%'
   OR district = 'District Pune';

-- Normalize address
UPDATE leads 
SET address = REPLACE(address, 'Pune District', 'Pune') 
WHERE address LIKE '%Pune District%';

UPDATE leads 
SET address = REPLACE(address, 'District Pune', 'Pune') 
WHERE address LIKE '%District Pune%';

UPDATE leads 
SET address = REPLACE(address, 'Pune, Pune', 'Pune') 
WHERE address LIKE '%Pune, Pune%';

UPDATE leads 
SET address = 'Pune' 
WHERE address IN ('Pune, Pune', 'Pune, Pune District', 'Pune District, Pune', 'Pune District');

-- Normalize area
UPDATE leads 
SET area = REPLACE(area, 'Pune District', 'Pune') 
WHERE area LIKE '%Pune District%';

UPDATE leads 
SET area = REPLACE(area, 'Pune, Pune', 'Pune') 
WHERE area LIKE '%Pune, Pune%';

UPDATE leads 
SET area = 'Pune' 
WHERE area IN ('Pune, Pune', 'Pune, Pune District', 'Pune District, Pune', 'Pune District');

-- 3. Statedistricts table
UPDATE statedistricts 
SET district_name = 'Pune' 
WHERE district_name = 'Pune District' 
   OR district_name LIKE '%Pune District%'
   OR district_name = 'District Pune';

-- 4. Public Inquiries table
UPDATE public_inquiries 
SET district = 'Pune' 
WHERE district = 'Pune District' 
   OR district LIKE '%Pune District%'
   OR district = 'District Pune';

UPDATE public_inquiries 
SET city = 'Pune' 
WHERE city = 'Pune District' 
   OR city LIKE '%Pune District%'
   OR city = 'District Pune';

-- 5. Employees table
UPDATE employees 
SET assigned_districts = REPLACE(assigned_districts, 'Pune District', 'Pune') 
WHERE assigned_districts LIKE '%Pune District%';

UPDATE employees 
SET assigned_districts = REPLACE(assigned_districts, 'District Pune', 'Pune') 
WHERE assigned_districts LIKE '%District Pune%';

UPDATE employees 
SET assigned_districts = REPLACE(assigned_districts, 'Pune,Pune', 'Pune') 
WHERE assigned_districts LIKE '%Pune,Pune%';

-- 6. Contractor Notes table
UPDATE contractor_notes 
SET target_districts = REPLACE(target_districts, 'Pune District', 'Pune') 
WHERE target_districts LIKE '%Pune District%';

UPDATE contractor_notes 
SET target_districts = REPLACE(target_districts, 'District Pune', 'Pune') 
WHERE target_districts LIKE '%District Pune%';

UPDATE contractor_notes 
SET target_districts = REPLACE(target_districts, 'Pune,Pune', 'Pune') 
WHERE target_districts LIKE '%Pune,Pune%';

-- 7. Subscription Packages table
UPDATE subscription_packages 
SET district = 'Pune' 
WHERE district = 'Pune District' 
   OR district LIKE '%Pune District%'
   OR district = 'District Pune';

-- 8. Profile Edit Requests table (JSON data)
UPDATE profile_edit_request 
SET old_data = REPLACE(old_data, 'Pune District', 'Pune') 
WHERE old_data LIKE '%Pune District%';

UPDATE profile_edit_request 
SET new_data = REPLACE(new_data, 'Pune District', 'Pune') 
WHERE new_data LIKE '%Pune District%';

-- 9. Profile History table (JSON snapshots)
UPDATE profile_history 
SET profile_snapshot = REPLACE(profile_snapshot, 'Pune District', 'Pune') 
WHERE profile_snapshot LIKE '%Pune District%';
