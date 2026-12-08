"""Genera datos ficticios exclusivamente para las ocho tablas del taller."""
from pathlib import Path
from uuid import UUID, uuid5
import json

ROOT = Path(__file__).resolve().parents[2]
HASHES = json.loads((ROOT/'03. BDD/passwords_demo_bcrypt.json').read_text(encoding='utf-8'))
NS = UUID('f885dc62-9972-4f72-b123-30bf09fd97b0')


def token(name):
    return str(uuid5(NS,name))


def sql(value):
    if value is None: return 'NULL'
    if isinstance(value,(int,float)): return str(value)
    return "'"+str(value).replace("'","''")+"'"


out = ['''-- Datos ficticios del taller. Coordenadas aproximadas de Pichincha.
-- No representan agencias reales. Hashes BCrypt validos para las claves demo.
-- Carga inicial atomica: si alguna de las ocho tablas contiene datos, se omite.
-- No se crean tablas de control ni se reinician saldos al repetir la carga.
USE eurekabank_db;
SET NAMES utf8mb4;
START TRANSACTION;
SET @cargar_demo = NOT EXISTS(SELECT 1 FROM clientes)
 AND NOT EXISTS(SELECT 1 FROM usuarios) AND NOT EXISTS(SELECT 1 FROM cuentas)
 AND NOT EXISTS(SELECT 1 FROM movimientos) AND NOT EXISTS(SELECT 1 FROM establecimientos)
 AND NOT EXISTS(SELECT 1 FROM codigos_qr) AND NOT EXISTS(SELECT 1 FROM pagos)
 AND NOT EXISTS(SELECT 1 FROM agencias);
''']


def insert(table,columns,rows):
    selected=[]
    for i,row in enumerate(rows):
        selected.append('SELECT '+', '.join(sql(v)+(f' AS c{j}' if i==0 else '') for j,v in enumerate(row)))
    out.append(f'INSERT INTO {table} ({", ".join(columns.split())})\nSELECT * FROM (\n  '+
               '\n  UNION ALL '.join(selected)+'\n) AS demo WHERE @cargar_demo;\n')


created='2026-11-25 09:00:00'
people=[
 (1,'DEMO-ADMIN','MONSTER','ADMINISTRADOR','MONSTER','ADMIN'),
 (2,'DEMO-CAJERO','ANA','CAJERA DEMO','CAJERO1','CAJERO'),
 (3,'1712345678','MATIAS SEBASTIAN','TORRES VILLACIS','CLIENTE1','CLIENTE'),
 (4,'1723456789','VALENTINA SOFIA','RAMIREZ LEON','CLIENTE2','CLIENTE'),
 (5,'1799999999001','MERCADO DEMO','PICHINCHA','COMERCIO1','CLIENTE'),
 (6,'1799999998001','CAFETERIA DEMO','CUMBAYA','COMERCIO2','CLIENTE'),
]
insert('clientes','id_cliente identificacion nombre apellido correo telefono fecha_registro',[
 (i,ident,n,a,user.lower()+'@eurekabank.example','0990000000',created) for i,ident,n,a,user,role in people])
insert('usuarios','id_usuario id_cliente username password_hash rol activo',[
 (i,i,user,HASHES[user],role,1) for i,ident,n,a,user,role in people])
accounts=[
 (1,3,'1000000001','AHORROS',454.50,'USD','ACTIVA',500.00),
 (2,4,'1000000002','AHORROS',2480.30,'USD','ACTIVA',2480.30),
 (3,3,'1000000003','CORRIENTE',5000.00,'USD','ACTIVA',5000.00),
 (4,5,'1000000004','COMERCIAL',1045.50,'USD','ACTIVA',1000.00),
 (5,6,'1000000005','COMERCIAL',300.00,'USD','ACTIVA',300.00),
 (6,3,'1000000006','AHORROS',25.00,'USD','INACTIVA',25.00),
]
insert('cuentas','id_cuenta id_cliente numero_cuenta tipo saldo moneda estado',[a[:7] for a in accounts])
insert('establecimientos','id_establecimiento nombre ruc direccion telefono correo id_cuenta_receptora estado fecha_registro',[
 (1,'Mercado Demo Pichincha','1799999999001','Quito - sector de prueba','020000000','mercado@eurekabank.example',4,'ACTIVO',created),
 (2,'Cafeteria Demo Cumbaya','1799999998001','Cumbaya - sector de prueba','020000000','cafe@eurekabank.example',5,'INACTIVO',created)])
insert('codigos_qr','id_qr id_establecimiento token estado fecha_creacion fecha_expiracion',[
 (1,1,token('token-valido'),'ACTIVO','2026-01-01 09:00:00','2099-12-31 23:59:59'),
 (2,1,token('token-expirado'),'ACTIVO','2020-01-01 09:00:00','2020-01-02 09:00:00'),
 (3,1,token('token-inactivo'),'INACTIVO','2026-01-01 09:00:00',None),
 (4,2,token('token-comercio-inactivo'),'ACTIVO','2026-01-01 09:00:00',None)])
insert('pagos','id_pago referencia id_cliente id_cuenta_origen id_establecimiento id_qr importe moneda estado clave_idempotencia fecha_pago fecha_creacion',[
 (1,'DEMO-PAGO-0001',3,1,1,1,45.50,'USD','CONFIRMADO','DEMO-local-pago-0001','2026-11-25 10:00:00','2026-11-25 10:00:00')])
movements=[(i,a[0],'DEPOSITO',a[7],created,'Apertura de prueba',a[7]) for i,a in enumerate(accounts,1)]
movements += [
 (7,1,'PAGO_QR_SALIDA',45.50,'2026-11-25 10:00:00','Pago QR DEMO-PAGO-0001',454.50),
 (8,4,'PAGO_QR_ENTRADA',45.50,'2026-11-25 10:00:00','Cobro QR DEMO-PAGO-0001',1045.50)]
insert('movimientos','id_movimiento id_cuenta tipo valor fecha descripcion saldo_resultante',movements)
places=[
 ('PIC-001','Quito La Carolina','Quito',-0.1854,-78.4842,'ACTIVA'),
 ('PIC-002','Quito Centro','Quito',-0.2200,-78.5120,'ACTIVA'),
 ('PIC-003','Cumbaya','Cumbaya',-0.2001,-78.4291,'ACTIVA'),
 ('PIC-004','Tumbaco','Tumbaco',-0.2110,-78.4019,'ACTIVA'),
 ('PIC-005','Sangolqui','Sangolqui',-0.3340,-78.4520,'ACTIVA'),
 ('PIC-006','Machachi','Machachi',-0.5104,-78.5671,'ACTIVA'),
 ('PIC-007','Cayambe','Cayambe',0.0418,-78.1452,'ACTIVA'),
 ('PIC-008','San Miguel de los Bancos','San Miguel de los Bancos',0.0250,-78.8950,'ACTIVA'),
 ('PIC-009','Pedro Vicente Maldonado','Pedro Vicente Maldonado',0.0830,-79.0520,'INACTIVA')]
insert('agencias','id_agencia codigo nombre direccion ciudad provincia telefono correo latitud longitud horario servicios estado fecha_registro',[
 (i,code,'Agencia Demo '+name,'Sector de prueba '+name,city,'Pichincha','020000000',code.lower()+'@eurekabank.example',lat,lon,'Lun-Vie 09:00-17:00','Caja, cuentas, cajero automatico',state,created)
 for i,(code,name,city,lat,lon,state) in enumerate(places,1)])
out.append('COMMIT;\n')
data='\n'.join(out)
for name in ['03. BDD/DATOS_PRUEBA_MASHUP.sql','04. SERVIDOR/02-datos.sql']:
    (ROOT/name).write_text(data,encoding='utf-8')
print('Carga preparada: 6 clientes, 6 usuarios, 6 cuentas, 8 movimientos, 2 comercios, 4 QR, 1 pago y 9 agencias.')
