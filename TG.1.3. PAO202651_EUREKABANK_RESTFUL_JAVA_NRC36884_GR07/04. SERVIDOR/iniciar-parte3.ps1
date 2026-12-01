param(
    [string]$PayaraHome = (Join-Path $env:USERPROFILE 'Payara_Server'),
    [string]$Maven = (Join-Path $env:USERPROFILE 'Documents/netbeans/java/maven/bin/mvn.cmd'),
    [string]$JavaHome = $env:JAVA_HOME
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$domainRoot = Join-Path $projectRoot 'target/parte3-domains'
$domainName = 'eurekabank-parte3'
$asadmin = Join-Path $PayaraHome 'bin/asadmin.bat'
if (-not $JavaHome) {
    $jdk = Get-ChildItem 'C:/Program Files/Java' -Directory -ErrorAction SilentlyContinue |
        Where-Object Name -Match '^jdk-(21|25)' | Sort-Object Name -Descending | Select-Object -First 1
    if ($jdk) { $JavaHome = $jdk.FullName }
}
if (-not $JavaHome -or -not (Test-Path -LiteralPath (Join-Path $JavaHome 'bin/java.exe'))) {
    throw 'Indica -JavaHome con un JDK compatible con tu Payara (21 o superior para Payara 7).'
}
foreach ($required in @($Maven, $asadmin)) {
    if (-not (Test-Path -LiteralPath $required)) { throw "Herramienta no encontrada: $required. Usa los parametros -Maven y -PayaraHome." }
}
$configuration = Join-Path $PSScriptRoot '.development.env'
if (-not (Test-Path -LiteralPath $configuration)) {
    throw 'Configura 04. SERVIDOR/.development.env para MySQL antes de iniciar. Consulta la documentacion de parte 3.'
}
$env:JAVA_HOME = $JavaHome
$env:ENV_FILE = $configuration
$env:EUREKABANK_URL = 'http://127.0.0.1:18080/EUREKABANK-RESTFUL/api'

function Invoke-Checked {
    param([string]$Executable, [string[]]$Parameters)
    & $Executable @Parameters
    if ($LASTEXITCODE -ne 0) { throw "Fallo el comando: $Executable (codigo $LASTEXITCODE)." }
}

Invoke-Checked 'docker' @('compose', '-f', (Join-Path $PSScriptRoot 'docker-compose.yml'), 'up', '-d', '--wait')
Invoke-Checked $Maven @('--batch-mode', '-f', (Join-Path $PSScriptRoot 'EUREKABANK/pom.xml'), 'clean', 'package')
Invoke-Checked $Maven @('--batch-mode', '-f', (Join-Path $projectRoot '04. CLIWEB/EUREKABANK_CLIWEB/pom.xml'), 'package')
New-Item -ItemType Directory -Path $domainRoot -Force | Out-Null
if (-not (Test-Path -LiteralPath (Join-Path $domainRoot "$domainName/config/domain.xml"))) {
    Invoke-Checked $asadmin @('create-domain', '--domaindir', $domainRoot, '--portbase', '18000', '--nopassword=true', $domainName)
}
$list = & $asadmin list-domains --domaindir $domainRoot 2>&1
if ($LASTEXITCODE -ne 0) { throw 'No se pudo consultar el dominio de pruebas.' }
if (-not ($list -match "$domainName\s+running")) {
    Invoke-Checked $asadmin @('start-domain', '--domaindir', $domainRoot, $domainName)
}
Invoke-Checked $asadmin @('--port', '18048', 'deploy', '--force=true', '--name', 'EUREKABANK-RESTFUL',
    (Join-Path $PSScriptRoot 'EUREKABANK/target/EUREKABANK-RESTFUL.war'))
Invoke-Checked $asadmin @('--port', '18048', 'deploy', '--force=true', '--name', 'EUREKABANK_CLIWEB_RESTFUL',
    (Join-Path $projectRoot '04. CLIWEB/EUREKABANK_CLIWEB/target/EUREKABANK_CLIWEB_RESTFUL.war'))
$agencias = Invoke-RestMethod 'http://127.0.0.1:18080/EUREKABANK-RESTFUL/api/agencias' -TimeoutSec 60
Write-Host "Agencias activas consultadas: $($agencias.Count)"
Write-Host 'Abrir http://localhost:18080/EUREKABANK_CLIWEB_RESTFUL/agencias'
