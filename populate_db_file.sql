USE cemetery_db;

-- ===== BURIALS =====
INSERT INTO burial_records
(deceased_last_name, deceased_first_name, deceased_middle_name,
 date_of_birth, date_of_death, date_of_burial,
 burial_type, lot_number, section, apartment_unit,
 payor_name, payment_status) VALUES
('Santos',    'Maria Clara',  'Reyes',   '1945-03-12', '2024-01-08', '2024-01-15', 'Niche',     'N-101', 'Section A', NULL,   'Juan Santos',     'Paid'),
('Dela Cruz', 'Jose',         'Mercado', '1950-07-22', '2024-02-14', '2024-02-20', 'Niche',     'N-102', 'Section A', NULL,   'Ana Dela Cruz',   'Paid'),
('Reyes',     'Andres',       'Bautista','1938-11-05', '2024-03-02', '2024-03-10', 'Niche',     'N-103', 'Section B', NULL,   'Pedro Reyes',     'Pending Payment'),
('Garcia',    'Lucia',        'Villanueva','1960-05-19','2024-04-11', '2024-04-18', 'Niche',     'N-104', 'Section B', NULL,   'Rosa Garcia',     'Paid'),
('Mendoza',   'Ramon',        'Cruz',    '1942-09-30', '2024-05-06', '2024-05-12', 'Niche',     'N-105', 'Section C', NULL,   'Luis Mendoza',    'Pending Payment'),

-- IDs 6-10: Apartment (apartment_unit + section used; lot_number can be NULL)
('Torres',    'Elena',        'Ramos',   '1955-02-14', '2024-06-01', '2024-06-08', 'Apartment', NULL,    'Section D', 'A-101','Carla Torres',    'Paid'),
('Flores',    'Miguel',       'Aquino',  '1948-08-23', '2024-07-03', '2024-07-10', 'Apartment', NULL,    'Section D', 'A-102','Ben Flores',      'Pending Payment'),
('Ramos',     'Isabel',       'Navarro', '1962-12-01', '2024-08-15', '2024-08-22', 'Apartment', NULL,    'Section E', 'B-201','Diego Ramos',     'Paid'),
('Villanueva','Carlos',       'Soriano', '1935-04-17', '2024-09-09', '2024-09-16', 'Apartment', NULL,    'Section E', 'B-202','Mia Villanueva',  'Paid'),
('Aquino',    'Teresa',       'Lim',     '1958-10-28', '2024-10-21', '2024-10-28', 'Apartment', NULL,    'Section F', 'C-301','Rafael Aquino',   'Pending Payment');

-- ===== CREMATIONS =====
INSERT INTO cremation_records
(deceased_last_name, deceased_first_name, deceased_middle_name,
 date_of_birth, date_of_death, date_of_cremation,
 funeral_home, payor_name, payment_status) VALUES
('Bautista',  'Fernando', 'Gomez',    '1950-01-15', '2024-02-20', '2024-02-25', 'Rizal Funeral',  'Sofia Bautista',   'Paid'),
('Navarro',   'Carmen',   'Diaz',     '1944-06-08', '2024-03-15', '2024-03-20', 'Veronica Funeral', 'Jorge Navarro',    'Paid'),
('Soriano',   'Alfredo',  'Pascual',  '1939-09-12', '2024-04-10', '2024-04-15', 'St. Peter Chapels',  'Liza Soriano',     'Pending Payment'),
('Lim',       'Bianca',   'Tan',      '1965-11-30', '2024-05-22', '2024-05-28', 'Loyola Memorial Chapels', 'Marco Lim',        'Paid'),
('Gomez',     'Ricardo',  'Santos',   '1952-03-04', '2024-06-18', '2024-06-23', 'Veronica Funeral', 'Nina Gomez',       'Paid'),
('Pascual',   'Rosario',  'Mendez',   '1947-07-19', '2024-07-30', '2024-08-04', 'Heavenly Gardens Crematory', 'Eduardo Pascual',  'Pending Payment'),
('Tan',       'Antonio',  'Go',       '1933-12-25', '2024-08-12', '2024-08-17', 'St. Peter Chapels',  'Grace Tan',        'Paid'),
('Mendez',    'Patricia', 'Castro',   '1970-04-02', '2024-09-05', '2024-09-10', 'St. Peter Chapels', 'Victor Mendez',    'Paid'),
('Castro',    'Emilio',   'Reyes',    '1941-08-14', '2024-10-01', '2024-10-06', 'Veronica Funeral', 'Diana Castro',     'Pending Payment'),
('Diaz',      'Gabriela', 'Morales',  '1959-05-27', '2024-11-11', '2024-11-16', 'Rizal Funeral',  'Ramon Diaz',       'Paid');

-- ===== PAYMENTS =====
INSERT INTO payment_records
(payor_name, payment_date, payment_amount, payment_type, burial_id, cremation_id) VALUES
-- Niche payments (burials 1, 2, 4 are Niche)
('Juan Santos',      '2024-01-10', 15000.00, 'Niche',     1,    NULL),
('Ana Dela Cruz',    '2024-02-16', 15000.00, 'Niche',     2,    NULL),
('Rosa Garcia',      '2024-04-14', 15000.00, 'Niche',     4,    NULL),

-- Apartment payments (burials 6, 8, 9 are Apartment)
('Carla Torres',     '2024-06-05', 45000.00, 'Apartment', 6,    NULL),
('Diego Ramos',      '2024-08-18', 50000.00, 'Apartment', 8,    NULL),
('Mia Villanueva',   '2024-09-12', 50000.00, 'Apartment', 9,    NULL),

-- Cremation payments (cremations 1, 2, 5, 7)
('Sofia Bautista',   '2024-02-22', 20000.00, 'Cremation', NULL, 1),
('Jorge Navarro',    '2024-03-18', 22000.00, 'Cremation', NULL, 2),
('Nina Gomez',       '2024-06-21', 20000.00, 'Cremation', NULL, 5),
('Grace Tan',        '2024-08-15', 25000.00, 'Cremation', NULL, 7);