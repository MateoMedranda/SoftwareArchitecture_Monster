$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot

function Read-Configuration([string]$File) {
    if (-not (Test-Path -LiteralPath $File)) { throw "Archivo de configuracion ausente: $File" }
    $values = @{}
    foreach ($line in Get-Content -LiteralPath $File) {
        if ($line -match '^\s*([^#\s=]+)\s*=(.*)$') {
            $key = $Matches[1]
            if ($values.ContainsKey($key)) { throw "Clave duplicada $key en $File" }
            $values[$key] = $Matches[2].Trim()
        }
    }
    return $values
}

$server = Read-Configuration (Join-Path $PSScriptRoot '.development.env')
$compose = Read-Configuration (Join-Path $root '03. BDD/Docker/.env')
$client = Read-Configuration (Join-Path $root '04. CLIWEB/EUREKABANK_CLIWEB/.development.env')
foreach ($key in @('MYSQL_HOST','MYSQL_PUERTO','MYSQL_DATABASE','MYSQL_USER','MYSQL_PASSWORD','MYSQL_SSL_MODE','JWT_SECRETO')) {
    if ([string]::IsNullOrWhiteSpace($server[$key])) { throw "Falta $key en el perfil del servidor." }
}
if ($server.JWT_SECRETO.Length -lt 32 -or $server.JWT_SECRETO -match 'CAMBIAR|CHANGE_ME|REPLACE') {
    throw 'JWT_SECRETO debe contener un secreto configurado de al menos 32 caracteres.'
}
if ($server.MYSQL_SSL_MODE -notin @('DISABLED','PREFERRED','REQUIRED','VERIFY_CA','VERIFY_IDENTITY')) {
    throw 'MYSQL_SSL_MODE no es un modo valido de Connector/J.'
}
if ([int]$server.MYSQL_PUERTO -lt 1 -or [int]$server.MYSQL_PUERTO -gt 65535) { throw 'Puerto MySQL invalido.' }
if ([int]$server.MYSQL_POOL_MIN -gt [int]$server.MYSQL_POOL_MAX) { throw 'MYSQL_POOL_MIN supera MYSQL_POOL_MAX.' }
$publishedPort = if ($compose.MYSQL_LOCAL_PORT) { $compose.MYSQL_LOCAL_PORT } else { '3308' }
$appPassword = if ($compose.MYSQL_APP_PASSWORD) { $compose.MYSQL_APP_PASSWORD } else { 'MONSTER9' }
if ($publishedPort -ne $server.MYSQL_PUERTO) { throw 'MYSQL_LOCAL_PORT y MYSQL_PUERTO no coinciden.' }
if ($appPassword -cne $server.MYSQL_PASSWORD) { throw 'La clave de aplicacion en Compose difiere del perfil del servidor.' }
if ($compose.JWT_SECRETO -and $compose.JWT_SECRETO -cne $server.JWT_SECRETO) { throw 'Los secretos JWT de los perfiles difieren.' }
$uri = $null
if (-not [Uri]::TryCreate($client.EUREKABANK_URL, [UriKind]::Absolute, [ref]$uri) -or $uri.Scheme -notin @('http','https')) {
    throw 'EUREKABANK_URL del cliente debe ser una URL HTTP(S) absoluta.'
}
Write-Host 'PASS servidor: variables requeridas presentes y sin duplicados'
Write-Host 'PASS JWT: configurado, longitud valida y consistente (valor oculto)'
Write-Host 'PASS MySQL: puerto y credenciales coherentes con Docker Compose'
Write-Host 'PASS cliente web: EUREKABANK_URL valida'
Write-Host 'PASS secretos: ningun valor sensible se imprime'
