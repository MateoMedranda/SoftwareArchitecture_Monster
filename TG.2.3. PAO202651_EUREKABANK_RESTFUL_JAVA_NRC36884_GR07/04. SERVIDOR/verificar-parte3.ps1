param(
    [string]$Api = 'http://127.0.0.1:18080/EUREKABANK-RESTFUL/api',
    [string]$Container = 'eurekabank_rest_mysql',
    [string]$Database = 'eurekabank_db',
    [string]$MySqlUser = 'MONSTER',
    [string]$MySqlPassword = $(if ($env:MYSQL_APP_PASSWORD) { $env:MYSQL_APP_PASSWORD } else { 'MONSTER9' })
)
$ErrorActionPreference = 'Stop'
$testCode = 'MAP03-' + [Guid]::NewGuid().ToString('N').Substring(0, 8)
function Invoke-TestSql([string]$Sql) {
    $result = & docker exec -e "MYSQL_PWD=$MySqlPassword" $Container mysql "--user=$MySqlUser" "--database=$Database" --batch --skip-column-names --execute $Sql
    if ($LASTEXITCODE -ne 0) { throw 'Fallo la consulta MySQL de verificacion.' }
    return $result
}
function Get-Agencies {
    $response = Invoke-RestMethod "$($Api.TrimEnd('/'))/agencias" -TimeoutSec 30
    # Invoke-RestMethod entrega el arreglo JSON como un objeto al pipeline.
    # Enumerar cada agencia permite filtrar propiedades con Where-Object.
    foreach ($agency in $response) { $agency }
}
function Assert-Result([bool]$Condition, [string]$Message) {
    if (-not $Condition) { throw $Message }
    Write-Host "PASS $Message"
}
$initial = @(Get-Agencies)
Assert-Result ($initial.Count -ge 5) 'MAP02 al menos cinco agencias activas disponibles'
$sqlIds = @(Invoke-TestSql "SELECT id_agencia FROM agencias WHERE estado='ACTIVA' AND latitud BETWEEN -90 AND 90 AND longitud BETWEEN -180 AND 180 ORDER BY id_agencia" | ForEach-Object { [string]$_ })
$apiIds = @($initial | ForEach-Object { [string]$_.id })
Assert-Result (@(Compare-Object $sqlIds $apiIds).Count -eq 0) 'MAP04 API coincide con agencias activas validas de MySQL'
Assert-Result (@($initial | Where-Object { $null -ne $_.correo -or $null -ne $_.fechaRegistro }).Count -eq 0) 'JSON sin campos administrativos'
try {
    # Solo se modifica un registro temporal identificado por codigo aleatorio.
    Invoke-TestSql "INSERT INTO agencias (codigo,nombre,direccion,ciudad,provincia,latitud,longitud,estado) VALUES ('$testCode','Agencia temporal MAP03','Direccion de prueba','Quito','Pichincha',-0.19,-78.49,'ACTIVA')" | Out-Null
    Assert-Result (@(Get-Agencies | Where-Object codigo -eq $testCode).Count -eq 1) 'MAP03 agencia nueva aparece sin reiniciar'
    Invoke-TestSql "UPDATE agencias SET estado='INACTIVA' WHERE codigo='$testCode'" | Out-Null
    Assert-Result (@(Get-Agencies | Where-Object codigo -eq $testCode).Count -eq 0) 'MAP04 agencia inactiva no aparece'
    Invoke-TestSql "UPDATE agencias SET estado='ACTIVA',latitud=91 WHERE codigo='$testCode'" | Out-Null
    Assert-Result (@(Get-Agencies | Where-Object codigo -eq $testCode).Count -eq 0) 'MAP12 coordenadas invalidas se excluyen'
} finally {
    Invoke-TestSql "DELETE FROM agencias WHERE codigo='$testCode'" | Out-Null
}
Assert-Result (@(Get-Agencies).Count -eq $initial.Count) 'Registro temporal eliminado y catalogo restaurado'
