USE cemetery_db;

-- Viewing payment records based on specified payment date (month and year)
SELECT *
FROM payment_records
WHERE MONTH(payment_date) = 6
  AND YEAR(payment_date) = 2027
ORDER BY payment_date;

-- Viewing payment records based on payment type
SELECT *
FROM payment_records
WHERE payment_type = 'Niche'
ORDER BY payment_date;
