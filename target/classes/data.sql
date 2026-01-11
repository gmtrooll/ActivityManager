-- Fisier data.sql pentru popularea initiala a bazei de date
-- @author Madar Gabriel
-- @version 10 Decembrie 2025

-- Utilizator demo (parola: parola123)
INSERT INTO users (first_name, last_name, email, password, created_at) VALUES
('Gabriel', 'Madar', 'gabriel@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsZ2WJMTXY.V7WqVHy', CURRENT_TIMESTAMP);

-- Activitati demo in diferite stari
INSERT INTO activities (title, description, status, category, start_date, due_date, priority, user_id, created_at, updated_at) VALUES
-- Activitate IN_PROGRESS
('Tema la Algoritmi', 'Implementare sortare quicksort si mergesort cu analiza complexitatii', 'IN_PROGRESS', 'CURS', 
 DATEADD('DAY', -5, CURRENT_TIMESTAMP), DATEADD('DAY', 2, CURRENT_TIMESTAMP), 4, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Activitate SUSPENDED
('Proiect Baze de Date', 'Design schema relationala pentru sistem de gestiune biblioteca', 'SUSPENDED', 'PROIECT',
 DATEADD('DAY', -10, CURRENT_TIMESTAMP), DATEADD('DAY', 7, CURRENT_TIMESTAMP), 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Activitate FINISHED
('Laborator Java Streams', 'Exercitii cu stream API, filter, map, reduce', 'FINISHED', 'LABORATOR',
 DATEADD('DAY', -15, CURRENT_TIMESTAMP), DATEADD('DAY', -3, CURRENT_TIMESTAMP), 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Activitate RESUMED
('Referat POO', 'Referat despre principiile SOLID si design patterns', 'RESUMED', 'CURS',
 DATEADD('DAY', -7, CURRENT_TIMESTAMP), DATEADD('DAY', 5, CURRENT_TIMESTAMP), 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Activitate urgenta (scadenta curand)
('Pregatire Examen Final', 'Review materie semestrul 1: Java, Spring, JPA', 'IN_PROGRESS', 'EXAMEN',
 DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', 1, CURRENT_TIMESTAMP), 5, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Activitate depasita
('Tema HTML/CSS', 'Creare pagina web personala responsive', 'IN_PROGRESS', 'LABORATOR',
 DATEADD('DAY', -20, CURRENT_TIMESTAMP), DATEADD('DAY', -2, CURRENT_TIMESTAMP), 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Indicatori de progres pentru prima activitate (Tema la Algoritmi)
INSERT INTO progress_indicators (name, completed, activity_id) VALUES
('Documentatie algoritmi', true, 1),
('Implementare quicksort', true, 1),
('Implementare mergesort', false, 1),
('Teste unitare', false, 1),
('Analiza complexitate', false, 1);

-- Indicatori pentru activitatea cu proiect
INSERT INTO progress_indicators (name, completed, activity_id) VALUES
('Analiza cerinte', true, 2),
('Diagrama ER', true, 2),
('Normalizare schema', false, 2);

-- Indicatori pentru laborator finalizat
INSERT INTO progress_indicators (name, completed, activity_id) VALUES
('Exercitiu filter', true, 3),
('Exercitiu map', true, 3),
('Exercitiu reduce', true, 3);
