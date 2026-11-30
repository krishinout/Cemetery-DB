USE cemetery_records;
-- Viewing burial records based on specified burial date (month and year) --
SELECT *
FROM burial_records
WHERE MONTH(date_of_burial) = 2
AND YEAR(date_of_burial) = 2026;

-- Viewing apartment records based on unit/section --
SELECT *
FROM burial_records
WHERE burial_type = 'Apartment'
AND section = 'Section B'
AND apartment_unit = 'A-102';

-- Viewing records based on type (Niche or Apartment) --
SELECT *
FROM burial_records
WHERE burial_type = 'Niche';

SELECT *
FROM burial_records
WHERE burial_type = 'Apartment';

-- Viewing burial records based on specified payment status --
SELECT *
FROM burial_records
WHERE payment_status = 'Paid';

SELECT *
FROM burial_records
WHERE payment_status = 'Pending Payment';