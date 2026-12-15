USE BancoDB;

-- ============================================================
-- Clientes
-- ============================================================
INSERT INTO Clientes (Cedula, Nombre, Apellido, FechaNacimiento, Genero, Estado) VALUES
('1712345678', 'Juan', 'Perez', '1981-03-15', 'MASCULINO', 'ACTIVO'),
('1712345679', 'Maria', 'Gomez', '1996-05-20', 'FEMENINO', 'ACTIVO'),
('1712345680', 'Pedro', 'Ramirez', '2004-01-10', 'MASCULINO', 'ACTIVO'),
('1712345681', 'Ana', 'Lopez', '1998-07-22', 'FEMENINO', 'INACTIVO'),
('1712345682', 'Carlos', 'Ruiz', '1991-08-05', 'MASCULINO', 'ACTIVO');

SELECT 'DML BancoDB (MySQL) ejecutado correctamente (Solo Clientes).' AS mensaje;
