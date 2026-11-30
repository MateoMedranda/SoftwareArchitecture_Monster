param([string]$Container = 'eurekabank_rest_mysql')
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$script:Passed = 0
$root = Split-Path $PSScriptRoot -Parent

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

$schema = (Get-FileHash -LiteralPath (Join-Path $root '03. BDD\EUREKABANK_MASHUP.sql')).Hash
foreach ($copy in @('03. BDD\EUREKABANK_MYSQL.sql','04. SERVIDOR\01-modelo.sql')) {
    if ((Get-FileHash -LiteralPath (Join-Path $root $copy)).Hash -ne $schema) { throw "Esquema desactualizado: $copy" }
}
if ((Get-FileHash -LiteralPath (Join-Path $root '03. BDD\DATOS_PRUEBA_MASHUP.sql')).Hash -ne
    (Get-FileHash -LiteralPath (Join-Path $PSScriptRoot '02-datos.sql')).Hash) { throw 'Copias de datos distintas.' }

$spec = Get-Content -LiteralPath (Join-Path $root '03. BDD\especificacion_taller.json') -Raw | ConvertFrom-Json
$expectedNames = ($spec.PSObject.Properties.Name | Sort-Object) -join ','
Assert-Sql 'Solo las ocho tablas documentadas, todas InnoDB' "SELECT GROUP_CONCAT(TABLE_NAME ORDER BY TABLE_NAME) FROM information_schema.tables WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE='BASE TABLE' AND ENGINE='InnoDB';" $expectedNames
Assert-Sql 'Sin vistas, tablas tecnicas, triggers, rutinas ni eventos' "SELECT (SELECT COUNT(*) FROM information_schema.tables WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE<>'BASE TABLE')=0 AND (SELECT COUNT(*) FROM information_schema.triggers WHERE TRIGGER_SCHEMA=DATABASE())=0 AND (SELECT COUNT(*) FROM information_schema.routines WHERE ROUTINE_SCHEMA=DATABASE())=0 AND (SELECT COUNT(*) FROM information_schema.events WHERE EVENT_SCHEMA=DATABASE())=0;"
Assert-Sql 'Base y cotejamiento del taller' "SELECT DATABASE()='eurekabank_db' AND DEFAULT_COLLATION_NAME='utf8mb4_unicode_ci' FROM information_schema.schemata WHERE SCHEMA_NAME=DATABASE();"

$columns = Invoke-Sql "SELECT JSON_OBJECT('tabla',TABLE_NAME,'columna',COLUMN_NAME,'tipo',COLUMN_TYPE,'nulo',IS_NULLABLE,'extra',EXTRA,'defecto',COLUMN_DEFAULT) FROM information_schema.columns WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME,ORDINAL_POSITION;"
if ($columns.Code -ne 0) { throw $columns.Text }
$actual = @{}
foreach ($line in ($columns.Text -split "`n")) {
    $item = $line | ConvertFrom-Json
    $actual[$item.tabla+'.'+$item.columna] = $item
}
$expectedCount=0
foreach ($table in $spec.PSObject.Properties) {
    foreach ($field in $table.Value.fields) {
        $expectedCount++
        $key=$table.Name+'.'+$field.name
        if (-not $actual.ContainsKey($key)) { throw "Falta columna documentada: $key" }
        $item=$actual[$key]
        $expectedType=$field.type.ToLowerInvariant()
        if ($expectedType -eq 'boolean') { $expectedType='tinyint(1)' }
        if ($item.tipo.ToLowerInvariant() -cne $expectedType) { throw "Tipo distinto: $key ($($item.tipo) / $expectedType)" }
        $expectedNull=if($field.mandatory){'NO'}else{'YES'}
        if ($item.nulo -cne $expectedNull) { throw "Nulabilidad distinta: $key" }
        if (($field.definition -match 'AUTO_INCREMENT') -ne ($item.extra -match 'auto_increment')) { throw "AUTO_INCREMENT distinto: $key" }
        $expectedDefault=$null
        if ($field.definition -match "DEFAULT\s+('([^']*)'|CURRENT_TIMESTAMP|TRUE|FALSE|[0-9.]+)") {
            $expectedDefault=if($matches[2]){$matches[2]}else{$matches[1]}
            if ($expectedDefault -eq 'TRUE') { $expectedDefault='1' }
            if ($expectedDefault -eq 'FALSE') { $expectedDefault='0' }
        }
        $liveDefault=if($null -eq $item.defecto){$null}else{[string]$item.defecto}
        if ($liveDefault -eq 'CURRENT_TIMESTAMP' -or $liveDefault -eq 'current_timestamp()') { $liveDefault='CURRENT_TIMESTAMP' }
        if ($liveDefault -cne $expectedDefault) { throw "DEFAULT distinto: $key ($liveDefault / $expectedDefault)" }
    }
}
if ($actual.Count -ne $expectedCount -or $expectedCount -ne 68) { throw "Columnas adicionales o faltantes ($($actual.Count) / $expectedCount)." }
$script:Passed++; Write-Host 'OK Las 68 columnas coinciden en tipo, nulabilidad, DEFAULT y AUTO_INCREMENT'

$fk = Invoke-Sql "SELECT CONCAT(TABLE_NAME,':',GROUP_CONCAT(COLUMN_NAME ORDER BY ORDINAL_POSITION),'->',REFERENCED_TABLE_NAME,':',GROUP_CONCAT(REFERENCED_COLUMN_NAME ORDER BY ORDINAL_POSITION)) FROM information_schema.key_column_usage WHERE TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME IS NOT NULL GROUP BY TABLE_NAME,CONSTRAINT_NAME,REFERENCED_TABLE_NAME;"
if($fk.Code -ne 0){throw $fk.Text}
$expectedFk=@(foreach($table in $spec.PSObject.Properties){foreach($f in $table.Value.fks){$table.Name+':'+($f[1] -join ',')+'->'+$f[2]+':'+($f[3] -join ',')}})
if ((($fk.Text -split "`n" | Sort-Object) -join "`n") -cne (($expectedFk | Sort-Object) -join "`n")) {throw 'Relaciones distintas a las nueve documentadas.'}
$script:Passed++; Write-Host 'OK Las 9 claves foraneas coinciden con el documento'

$unique = Invoke-Sql "SELECT CONCAT(TABLE_NAME,':',GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX)) FROM information_schema.statistics WHERE TABLE_SCHEMA=DATABASE() AND NON_UNIQUE=0 GROUP BY TABLE_NAME,INDEX_NAME;"
$expectedUnique=@(foreach($table in $spec.PSObject.Properties){$table.Name+':'+($table.Value.pk -join ',');foreach($u in $table.Value.unique){$table.Name+':'+($u[1] -join ',')}})
if($unique.Code -ne 0 -or (($unique.Text -split "`n" | Sort-Object) -join "`n") -cne (($expectedUnique | Sort-Object) -join "`n")){throw 'Claves primarias o unicas distintas al documento.'}
$script:Passed++; Write-Host 'OK Claves primarias y UNIQUE documentadas, sin claves unicas adicionales'
Assert-Sql 'Unico CHECK del DDL: importe positivo del pago' "SELECT COUNT(*)=1 AND SUM(CONSTRAINT_NAME='chk_pago_importe')=1 FROM information_schema.check_constraints WHERE CONSTRAINT_SCHEMA=DATABASE();"
Assert-Sql 'Indice de estado de agencias del taller' "SELECT COUNT(*)=1 FROM information_schema.statistics WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='agencias' AND INDEX_NAME='idx_agencia_estado' AND COLUMN_NAME='estado' AND NON_UNIQUE=1;"

Assert-Sql '6 clientes y 6 usuarios, hashes BCrypt' "SELECT (SELECT COUNT(*) FROM clientes)=6 AND COUNT(*)=6 AND SUM(CHAR_LENGTH(password_hash)=60 AND LEFT(password_hash,4) IN (CHAR(36,50,98,36),CHAR(36,50,97,36)))=6 FROM usuarios;"
Assert-Sql '9 agencias ficticias de Pichincha con coordenadas validas' "SELECT COUNT(*)=9 AND SUM(provincia='Pichincha' AND latitud BETWEEN -1 AND 1 AND longitud BETWEEN -80 AND -77)=9 FROM agencias;"
Assert-Sql '8 agencias activas y una inactiva' "SELECT SUM(estado='ACTIVA')=8 AND SUM(estado='INACTIVA')=1 FROM agencias;"
Assert-Sql 'Saldos del ejemplo QR' "SELECT SUM(numero_cuenta='1000000001' AND saldo=454.50)=1 AND SUM(numero_cuenta='1000000004' AND saldo=1045.50)=1 FROM cuentas;"
Assert-Sql 'Total de saldos iniciales conservado' 'SELECT SUM(saldo)=9305.30 FROM cuentas;'
Assert-Sql 'Cada cuenta tiene saldo igual al ultimo movimiento' 'SELECT COUNT(*)=0 FROM cuentas c WHERE c.saldo<>(SELECT m.saldo_resultante FROM movimientos m WHERE m.id_cuenta=c.id_cuenta ORDER BY m.fecha DESC,m.id_movimiento DESC LIMIT 1);'
Assert-Sql 'Pago QR con cliente, cuenta y comercio coherentes' "SELECT COUNT(*)=1 FROM pagos p JOIN cuentas c ON c.id_cuenta=p.id_cuenta_origen AND c.id_cliente=p.id_cliente JOIN codigos_qr q ON q.id_qr=p.id_qr AND q.id_establecimiento=p.id_establecimiento WHERE p.referencia='DEMO-PAGO-0001';"
Assert-Sql 'Debito y credito de prueba equilibrados' "SELECT COUNT(*)=2 AND SUM(CASE WHEN tipo='PAGO_QR_SALIDA' THEN -valor ELSE valor END)=0 FROM movimientos WHERE descripcion LIKE '%DEMO-PAGO-0001';"
Assert-Sql 'QR vigente, expirado e inactivo para pruebas' "SELECT SUM(estado='ACTIVO' AND fecha_expiracion>NOW())>=1 AND SUM(fecha_expiracion<NOW())>=1 AND SUM(estado='INACTIVO')>=1 FROM codigos_qr;"
Assert-Sql 'MONSTER consulta las tablas del taller' 'SELECT COUNT(*)=9 FROM agencias;' -App
Assert-Sql 'MONSTER opera con rollback' 'START TRANSACTION; UPDATE cuentas SET saldo=saldo+1 WHERE id_cuenta=1; SELECT ROW_COUNT()=1; ROLLBACK;' -App

Assert-Rejected 'Numero de cuenta duplicado' "UPDATE cuentas SET numero_cuenta='1000000001' WHERE id_cuenta=2" 1062
Assert-Rejected 'Cuenta con cliente inexistente' 'UPDATE cuentas SET id_cliente=999999 WHERE id_cuenta=1' 1452
Assert-Rejected 'QR inexistente en un pago' 'UPDATE pagos SET id_qr=999999 WHERE id_pago=1' 1452
Assert-Rejected 'Token QR duplicado' 'UPDATE codigos_qr q JOIN codigos_qr otro ON otro.id_qr=1 SET q.token=otro.token WHERE q.id_qr=2' 1062
Assert-Rejected 'Importe de pago no positivo' 'UPDATE pagos SET importe=0 WHERE id_pago=1' 3819
Assert-Rejected 'Estado fuera del ENUM de agencias' "UPDATE agencias SET estado='INVALIDO' WHERE id_agencia=1" 1265
Assert-Rejected 'Pago duplicado por idempotencia' "INSERT INTO pagos SELECT 999,'TEST-REFERENCIA',id_cliente,id_cuenta_origen,id_establecimiento,id_qr,importe,moneda,estado,clave_idempotencia,fecha_pago,fecha_creacion FROM pagos WHERE id_pago=1" 1062
Assert-Rejected 'Aplicacion sin permisos de ALTER' 'ALTER TABLE cuentas ADD COLUMN test_no_permitido INT' 1142 -App

$balanceSql='SELECT GROUP_CONCAT(CONCAT(numero_cuenta,CHAR(58),saldo) ORDER BY numero_cuenta) FROM cuentas;'
$before=Invoke-Sql $balanceSql
if($before.Code -ne 0){throw $before.Text}
Assert-Rejected 'Fallo en movimiento de credito revierte el debito previo' "UPDATE cuentas SET saldo=saldo-10 WHERE id_cuenta=1; INSERT INTO movimientos(id_cuenta,tipo,valor,saldo_resultante) VALUES(999999,'PAGO_QR_ENTRADA',10,10)" 1452
Assert-Sql 'Saldos conservados despues del fallo' $balanceSql $before.Text.Trim()
$seed=Get-Content -LiteralPath (Join-Path $PSScriptRoot '02-datos.sql') -Raw
$replay=Invoke-Sql $seed
if($replay.Code -ne 0){throw $replay.Text}
Assert-Sql 'Repetir carga no restablece saldos' $balanceSql $before.Text.Trim()
Assert-Sql 'Repetir carga no duplica registros' 'SELECT (SELECT COUNT(*) FROM pagos)=1 AND (SELECT COUNT(*) FROM movimientos)=8 AND (SELECT COUNT(*) FROM clientes)=6;'
Write-Host "$script:Passed verificaciones correctas. Esquema: 8 tablas, 68 columnas y 9 relaciones, sin objetos adicionales."
