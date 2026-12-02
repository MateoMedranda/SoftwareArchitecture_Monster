param([string]$Container = 'eurekabank_rest_mysql')
$ErrorActionPreference = 'Continue'
$PSNativeCommandUseErrorActionPreference = $false
$script:Passed = 0

function Invoke-Sql([string]$Sql, [switch]$App) {
    $command = if ($App) {
        'MYSQL_PWD="$MYSQL_PASSWORD" exec mysql -u"$MYSQL_USER" --default-character-set=utf8mb4 --batch --raw --skip-column-names eurekabank_db'
    } else {
        'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot --default-character-set=utf8mb4 --batch --raw --skip-column-names eurekabank_db'
    }
    $result = $Sql | & docker exec -i $Container sh -c $command 2>&1
    return @{ Code = $LASTEXITCODE; Text = ($result | ForEach-Object { "$_" }) -join "`n" }
}
function Assert-Sql([string]$Name, [string]$Sql, [string]$Expected = '1', [switch]$App) {
    $result = Invoke-Sql $Sql -App:$App
    if ($result.Code -ne 0 -or $result.Text.Trim() -cne $Expected) {
        throw "$Name : esperado '$Expected'; recibido '$($result.Text)' (exit $($result.Code))."
    }
    $script:Passed++; Write-Host "OK $Name"
}
function Assert-Rejected([string]$Name, [string]$Sql, [int]$ErrorCode, [switch]$App) {
    $result = Invoke-Sql "START TRANSACTION; $Sql; ROLLBACK;" -App:$App
    if ($result.Code -eq 0 -or $result.Text -notmatch "ERROR $ErrorCode ") {
        throw "$Name : se esperaba ERROR $ErrorCode; recibido '$($result.Text)'."
    }
    $script:Passed++; Write-Host "OK $Name (rechazo $ErrorCode)"
}

$expected = 'agencias,CODIGO_QR,CUENTA,ESTABLECIMIENTO,PAGO,PERTENECE,ROL,SUCURSAL,TOKEN,TRANSACCION,USUARIO'
Assert-Sql 'Once tablas del servidor, QR y agencias, todas InnoDB' "SELECT GROUP_CONCAT(TABLE_NAME ORDER BY LOWER(TABLE_NAME)) FROM information_schema.tables WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE='BASE TABLE' AND ENGINE='InnoDB';" $expected
Assert-Sql 'Agencias activas con coordenadas validas' "SELECT COUNT(*)>=5 FROM agencias WHERE estado='ACTIVA' AND latitud BETWEEN -90 AND 90 AND longitud BETWEEN -180 AND 180;"
Assert-Sql 'Base eurekabank_db con utf8mb4' "SELECT DATABASE()='eurekabank_db' AND DEFAULT_COLLATION_NAME='utf8mb4_unicode_ci' FROM information_schema.schemata WHERE SCHEMA_NAME=DATABASE();"
Assert-Sql 'Sin vistas, triggers, rutinas ni eventos' "SELECT (SELECT COUNT(*) FROM information_schema.tables WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE<>'BASE TABLE')=0 AND (SELECT COUNT(*) FROM information_schema.triggers WHERE TRIGGER_SCHEMA=DATABASE())=0 AND (SELECT COUNT(*) FROM information_schema.routines WHERE ROUTINE_SCHEMA=DATABASE())=0 AND (SELECT COUNT(*) FROM information_schema.events WHERE EVENT_SCHEMA=DATABASE())=0;"
Assert-Sql 'Relaciones del servidor y QR' "SELECT COUNT(*)=12 FROM information_schema.key_column_usage WHERE TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME IS NOT NULL;"

Assert-Sql 'Roles ADMIN, CAJERO y CLIENTE' "SELECT GROUP_CONCAT(ROL_NOMBRE ORDER BY ROL_NOMBRE)='ADMIN,CAJERO,CLIENTE' FROM ROL;"
Assert-Sql 'Cinco usuarios demo con SHA-256' "SELECT COUNT(*)=5 AND SUM(CHAR_LENGTH(USUARIO_CONTRASEANIA)=64)=5 FROM USUARIO;"
Assert-Sql 'Cinco cuentas con numero unico' "SELECT COUNT(*)=5 AND COUNT(DISTINCT CUENTA_NUMERO)=5 FROM CUENTA;"
Assert-Sql 'Saldos demo del pago QR' "SELECT SUM(CUENTA_NUMERO='1000000001' AND CUENTA_SALDO=454.50)=1 AND SUM(CUENTA_NUMERO='1000000004' AND CUENTA_SALDO=1045.50)=1 FROM CUENTA;"
Assert-Sql 'Establecimiento activo con cuenta unica' "SELECT COUNT(*)=1 AND SUM(ESTABLECIMIENTO_ESTADO='ACTIVO')=1 FROM ESTABLECIMIENTO;"
Assert-Sql 'QR vigente, expirado e inactivo' "SELECT SUM(QR_ESTADO='ACTIVO' AND QR_EXPIRA_EN>NOW())>=1 AND SUM(QR_EXPIRA_EN<NOW())>=1 AND SUM(QR_ESTADO='INACTIVO')>=1 FROM CODIGO_QR;"
Assert-Sql 'Pago demo confirmado e idempotente' "SELECT COUNT(*)=1 AND SUM(PAGO_ESTADO='CONFIRMADO' AND PAGO_IMPORTE=45.50)=1 FROM PAGO;"
Assert-Sql 'Debito y credito del pago equilibrados' "SELECT COUNT(*)=2 AND SUM(CASE WHEN TRANSACCION_TIPO LIKE 'PAGO_QR_SALIDA%' THEN -TRANSACCION_SALDO ELSE TRANSACCION_SALDO END)=0 FROM TRANSACCION WHERE TRANSACCION_TIPO LIKE '%DEMO-PAGO-0001';"

Assert-Sql 'MONSTER consulta los datos' 'SELECT COUNT(*)=1 FROM ESTABLECIMIENTO;' -App
Assert-Sql 'MONSTER opera con rollback' 'START TRANSACTION; UPDATE CUENTA SET CUENTA_SALDO=CUENTA_SALDO+1 WHERE CUENTA_NUMERO=''1000000001''; SELECT ROW_COUNT()=1; ROLLBACK;' -App

Assert-Rejected 'Numero de cuenta duplicado' "UPDATE CUENTA SET CUENTA_NUMERO='1000000001' WHERE CUENTA_NUMERO='1000000002'" 1062
Assert-Rejected 'RUC duplicado' "INSERT INTO ESTABLECIMIENTO (ESTABLECIMIENTO_ID,ESTABLECIMIENTO_NOMBRE,ESTABLECIMIENTO_RUC,CUENTA_ID,ESTABLECIMIENTO_ESTADO) VALUES ('99999999-9999-4999-8999-999999999998','Comercio duplicado','1799999999001','1861a565-3b19-4efe-baa9-e8f964578e5f','ACTIVO')" 1062
Assert-Rejected 'Token QR duplicado' "UPDATE CODIGO_QR SET QR_TOKEN='ba63ecb3-05b2-533a-93d5-eb886e577b22' WHERE QR_ID='33333333-3333-4333-8333-333333333333'" 1062
Assert-Rejected 'Importe de pago no positivo' "UPDATE PAGO SET PAGO_IMPORTE=0 WHERE PAGO_ID='55555555-5555-4555-8555-555555555555'" 3819
Assert-Rejected 'Idempotencia duplicada' "INSERT INTO PAGO SELECT '99999999-9999-4999-8999-999999999999','TEST-REF',USUARIO_ID,CUENTA_ORIGEN_ID,ESTABLECIMIENTO_ID,QR_ID,PAGO_IMPORTE,PAGO_MONEDA,PAGO_ESTADO,PAGO_CLAVE_IDEMPOTENCIA,PAGO_FECHA_PAGO,PAGO_CREADO_EN FROM PAGO WHERE PAGO_REFERENCIA='DEMO-PAGO-0001'" 1062
Assert-Rejected 'Aplicacion sin permisos de ALTER' 'ALTER TABLE CUENTA ADD COLUMN test_no_permitido INT' 1142 -App

Write-Host "$script:Passed verificaciones correctas. Esquema del servidor: 11 tablas con QR y agencias."
# Los rechazos SQL esperados no deben dejar un codigo de salida de error.
$global:LASTEXITCODE = 0
