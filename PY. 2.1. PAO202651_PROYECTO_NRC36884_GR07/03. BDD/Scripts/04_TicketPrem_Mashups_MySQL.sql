-- Migración TicketPrem para OSRM y pagos QR (ejecutar una sola vez).
ALTER TABLE Estadios
    ADD COLUMN Direccion VARCHAR(200) NULL,
    ADD COLUMN Latitud DECIMAL(10,7) NULL,
    ADD COLUMN Longitud DECIMAL(10,7) NULL;

UPDATE Estadios SET Direccion='1 MetLife Stadium Dr, East Rutherford, NJ 07073, USA', Latitud=40.8136, Longitud=-74.0745 WHERE Codigo='EST-001';
UPDATE Estadios SET Direccion='1 AT&T Way, Arlington, TX 76011, USA', Latitud=32.7473, Longitud=-97.0945 WHERE Codigo='EST-002';
UPDATE Estadios SET Direccion='1 Arrowhead Dr, Kansas City, MO 64129, USA', Latitud=39.0489, Longitud=-94.4839 WHERE Codigo='EST-003';
UPDATE Estadios SET Direccion='NRG Pkwy, Houston, TX 77054, USA', Latitud=29.6847, Longitud=-95.4107 WHERE Codigo='EST-004';
UPDATE Estadios SET Direccion='1 AMB Dr NW, Atlanta, GA 30313, USA', Latitud=33.7554, Longitud=-84.4008 WHERE Codigo='EST-005';
UPDATE Estadios SET Direccion='1001 Stadium Dr, Inglewood, CA 90301, USA', Latitud=33.9535, Longitud=-118.3392 WHERE Codigo='EST-006';
UPDATE Estadios SET Direccion='One Lincoln Financial Field Way, Philadelphia, PA 19148, USA', Latitud=39.9008, Longitud=-75.1675 WHERE Codigo='EST-007';
UPDATE Estadios SET Direccion='800 Occidental Ave S, Seattle, WA 98134, USA', Latitud=47.5952, Longitud=-122.3316 WHERE Codigo='EST-008';
UPDATE Estadios SET Direccion='4900 Marie P DeBartolo Way, Santa Clara, CA 95054, USA', Latitud=37.4033, Longitud=-121.9694 WHERE Codigo='EST-009';
UPDATE Estadios SET Direccion='1 Patriot Pl, Foxborough, MA 02035, USA', Latitud=42.0909, Longitud=-71.2643 WHERE Codigo='EST-010';
UPDATE Estadios SET Direccion='347 Don Shula Dr, Miami Gardens, FL 33056, USA', Latitud=25.9580, Longitud=-80.2389 WHERE Codigo='EST-011';
UPDATE Estadios SET Direccion='Calz. de Tlalpan 3465, Sta. Úrsula Coapa, Coyoacán, 04650 Ciudad de México, México', Latitud=19.3029, Longitud=-99.1505 WHERE Codigo='EST-012';
UPDATE Estadios SET Direccion='Av. Pablo Livas 2011, La Pastora, 67140 Guadalupe, Nuevo León, México', Latitud=25.6692, Longitud=-100.2440 WHERE Codigo='EST-013';
UPDATE Estadios SET Direccion='Circuito J.V.C. 2800, El Bajío, 45014 Zapopan, Jalisco, México', Latitud=20.6829, Longitud=-103.4645 WHERE Codigo='EST-014';
UPDATE Estadios SET Direccion='777 Pacific Blvd, Vancouver, BC V6B 4Y8, Canada', Latitud=49.2768, Longitud=-123.1119 WHERE Codigo='EST-015';
UPDATE Estadios SET Direccion='170 Princes’ Blvd, Toronto, ON M6K 3C3, Canada', Latitud=43.6332, Longitud=-79.4186 WHERE Codigo='EST-016';

CREATE TABLE PagosQR (
    Id CHAR(36) NOT NULL,
    FacturaNumero VARCHAR(40) NOT NULL,
    Importe DECIMAL(18,2) NOT NULL,
    Moneda CHAR(3) NOT NULL DEFAULT 'USD',
    Estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    Payload TEXT NOT NULL,
    FechaCreacion DATETIME(6) NOT NULL,
    FechaExpiracion DATETIME(6) NOT NULL,
    FechaConfirmacion DATETIME(6) NULL,
    CONSTRAINT PK_PagosQR PRIMARY KEY (Id),
    CONSTRAINT FK_PagosQR_Facturas FOREIGN KEY (FacturaNumero)
        REFERENCES Facturas (Numero) ON DELETE CASCADE,
    INDEX IX_PagosQR_Factura (FacturaNumero),
    INDEX IX_PagosQR_EstadoExpira (Estado, FechaExpiracion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
