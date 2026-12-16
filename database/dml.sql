INSERT INTO employees (full_name, employee_number, birth_date, phone, password, role)
VALUES ('Anel Saenz', 'EMP32901', '1992-04-02', '6862921129', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'EMPLOYEE')
ON CONFLICT (employee_number) DO NOTHING;

INSERT INTO categories (name, description, daily_rate) VALUES
('Economico', 'Vehiculo compacto de bajo consumo', 500.00),
('Sedan', 'Vehiculo cómodo para ciudad y carretera', 800.00),
('SUV', 'Camioneta amplia familiar', 1200.00)
ON CONFLICT (name) DO NOTHING;

INSERT INTO vehicles (brand, model, year, plate, color, status, category_id) VALUES
('Nissan', 'March', 2023, 'ABC-123', 'Blanco', 'AVAILABLE', 1),
('Toyota', 'Corolla', 2024, 'DEF-456', 'Gris', 'AVAILABLE', 2),
('Honda', 'CR-V', 2023, 'GHI-789', 'Negro', 'MAINTENANCE', 3),
('Ford', 'Focus', 2026, 'JKL-012', 'Rojo', 'AVAILABLE', 2)
ON CONFLICT (plate) DO NOTHING;

INSERT INTO clients (full_name, address, birth_date, phone) VALUES
('Alejandra Aguirre', 'Av. Bedar 220, Lomas Altas', '1990-08-20', '6863573433');
