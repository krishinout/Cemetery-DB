USE cemetery_db;

-- Viewing payment records based on specified payment date (month and year)
SELECT *
FROM cremation_records
WHERE MONTH(date_of_cremation) = 6
	AND YEAR(date_of_cremation) = 2027
ORDER BY date_of_cremation;

-- Viewing payment records based on payment type
SELECT *
FROM payment_records
WHERE payment_type = 'Niche'
ORDER BY payment_date;