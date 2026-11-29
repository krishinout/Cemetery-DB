USE cemetery_records;
-- Viewing cremation records based on specified cremation date (month and year)
SELECT * 
FROM cremation_records
WHERE MONTH(date_of_cremation) = 6
	AND YEAR(date_of_cremation) = 2027
ORDER BY date_of_cremation;

-- Viewing cremation records based on funeral home
SELECT *
FROM cremation_records
WHERE funeral_home = 'Sample Name'
ORDER BY funeral_home;

-- Viewing cremation records based on specified payment status
SELECT * FROM cremation_records
WHERE payment_status = 'Pending Payment';