param(
    [string]$ApiBase = 'http://localhost:9080/EUREKABANK-RESTFUL/api',
    [string]$Usuario = 'MONSTER',
    [string]$Contrasenia = 'MONSTER9',
    [string]$EstablecimientoId = ''
)

$ErrorActionPreference = 'Stop'

function Invoke-Api([string]$Method, [string]$Ruta, [hashtable]$Headers, $Body = $null) {
    $parametros = @{
        Uri         = "$ApiBase$Ruta"
        Method      = $Method
        Headers     = $Headers
        TimeoutSec  = 30
    }
    if ($null -ne $Body) {
        $parametros.ContentType = 'application/json'
        $parametros.Body = ($Body | ConvertTo-Json -Depth 8)
    }
    return Invoke-RestMethod @parametros
}

Write-Host '1. Iniciando sesion...' -ForegroundColor Cyan
$login = Invoke-Api 'POST' '/auth/login' @{} @{
    usuario = $Usuario
    contrasenia = $Contrasenia
}
if (-not $login.token) {
    throw 'El login no devolvio un token.'
}
$headers = @{ Authorization = "Bearer $($login.token)" }
Write-Host "   OK: $($login.usuarioNombre) / $($login.rolNombre)" -ForegroundColor Green

if ([string]::IsNullOrWhiteSpace($EstablecimientoId)) {
    Write-Host '2. Buscando un establecimiento activo...' -ForegroundColor Cyan
    $establecimientos = Invoke-Api 'GET' '/qr/establecimientos' $headers
    $establecimiento = $establecimientos |
        Where-Object { $_.establecimientoEstado -eq 'ACTIVO' } |
        Select-Object -First 1
    if ($null -eq $establecimiento) {
        throw 'No hay establecimientos activos. Registre uno primero.'
    }
    $EstablecimientoId = $establecimiento.establecimientoId
} else {
    $establecimiento = Invoke-Api 'GET' "/qr/establecimientos" $headers |
        Where-Object { $_.establecimientoId -eq $EstablecimientoId } |
        Select-Object -First 1
}

Write-Host "   Establecimiento: $($establecimiento.establecimientoNombre)" -ForegroundColor Green
Write-Host "   ID: $EstablecimientoId" -ForegroundColor DarkGray

Write-Host '3. Creando un QR con vigencia de 30 dias...' -ForegroundColor Cyan
$qr = Invoke-Api 'POST' "/qr/establecimientos/$EstablecimientoId/codigos?diasVigencia=30" $headers
Write-Host "   QR_ID: $($qr.qrId)" -ForegroundColor Green
Write-Host "   Token: $($qr.qrToken)" -ForegroundColor Green
Write-Host "   Estado: $($qr.qrEstado)" -ForegroundColor Green
Write-Host "   Contenido: $($qr.contenido)" -ForegroundColor Green
Write-Host "   Expira: $($qr.qrExpiraEn)" -ForegroundColor Green

Write-Host '4. Validando el QR recien creado...' -ForegroundColor Cyan
$validacion = Invoke-Api 'GET' "/qr/validar/$($qr.qrToken)" $headers
if ($validacion.qrToken -ne $qr.qrToken) {
    throw 'La validacion devolvio un token distinto.'
}
if ($validacion.contenido -ne $qr.contenido) {
    throw 'La validacion devolvio un contenido distinto.'
}
Write-Host "   OK: $($validacion.establecimientoNombre)" -ForegroundColor Green
Write-Host "   Cuenta receptora: $($validacion.cuentaReceptoraEnmascarada)" -ForegroundColor Green

Write-Host '5. Descargando la imagen PNG...' -ForegroundColor Cyan
$imagen = Join-Path $PSScriptRoot "qr-$($qr.qrId).png"
$http = & curl.exe -sS -o $imagen -w '%{http_code}' `
    -H "Authorization: Bearer $($login.token)" `
    "$ApiBase/qr/imagen/$($qr.qrId)"
if ($http -ne '200' -or -not (Test-Path $imagen)) {
    throw "No se pudo descargar la imagen. HTTP $http"
}
$archivo = Get-Item $imagen
Write-Host "   OK: $($archivo.FullName) ($($archivo.Length) bytes)" -ForegroundColor Green

Write-Host ''
Write-Host 'Flujo completado correctamente.' -ForegroundColor Green
Write-Host "Token para escanear o validar: $($qr.qrToken)"
Write-Host "Imagen generada: $($archivo.FullName)"
