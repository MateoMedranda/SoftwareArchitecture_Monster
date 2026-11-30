USE eurekabank_db;
SELECT VERSION() AS version_mysql, DATABASE() AS base, @@time_zone AS zona_horaria;
SHOW TABLES;
SELECT codigo,nombre,ciudad,provincia,latitud,longitud,estado FROM agencias ORDER BY codigo;
SELECT * FROM agencias WHERE estado='ACTIVA' ORDER BY codigo;
SELECT u.username,c.numero_cuenta,c.saldo,c.moneda,c.estado FROM cuentas c
JOIN usuarios u ON u.id_cliente=c.id_cliente ORDER BY u.username,c.numero_cuenta;
SELECT p.referencia,e.nombre AS comercio,p.importe,p.moneda,p.estado,
  origen.numero_cuenta AS cuenta_origen,destino.numero_cuenta AS cuenta_destino
FROM pagos p JOIN establecimientos e USING(id_establecimiento)
JOIN cuentas origen ON origen.id_cuenta=p.id_cuenta_origen
JOIN cuentas destino ON destino.id_cuenta=e.id_cuenta_receptora;
SELECT * FROM movimientos ORDER BY fecha,id_movimiento;
SELECT e.nombre,q.estado,q.fecha_expiracion,CONCAT('EUREKABANK|PAY|',q.token) AS contenido_qr
FROM codigos_qr q JOIN establecimientos e USING(id_establecimiento);
SELECT SUM(saldo) AS total_saldos_usd FROM cuentas WHERE moneda='USD';
