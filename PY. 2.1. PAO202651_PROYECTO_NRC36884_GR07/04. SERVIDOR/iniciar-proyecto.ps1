param([string]$JavaHome='C:\Program Files\Java\jdk-17',[string]$Maven='C:\Users\USER\Documents\netbeans\java\maven\bin\mvn.cmd',[switch]$SinCompilar)
$ErrorActionPreference='Stop'
$raiz=Split-Path -Parent $PSScriptRoot
$env:JAVA_HOME=$JavaHome
$env:PATH=(Join-Path $JavaHome 'bin')+';'+$env:PATH
if(-not $SinCompilar){foreach($proyecto in @('04. SERVIDOR\TICKETPREMIUM','04. CLIWEB\TICKETPREMIUM_CLIWEB','04. CLIESC\TICKETPREMIUM_CLIESC','04. CLICON\TICKETPREMIUM_CLICON')){& $Maven -B -q -f (Join-Path $raiz ($proyecto+'\pom.xml')) package;if($LASTEXITCODE -ne 0){throw ('Error al compilar '+$proyecto)}}}
& docker compose --project-directory (Join-Path $raiz '03. BDD\Docker') up -d --wait
if($LASTEXITCODE -ne 0){throw 'No se pudo iniciar MySQL'}
& docker compose -f (Join-Path $PSScriptRoot 'docker-compose.payara.yml') up -d
if($LASTEXITCODE -ne 0){throw 'No se pudo iniciar Payara'}
Write-Host 'Espere el despliegue de Payara (aproximadamente 1 minuto).'
Write-Host 'Web: http://localhost:9083/TICKETPREMIUM_CLIWEB_RESTFUL/'
Write-Host 'API: http://localhost:9083/TICKETPREMIUM_RESTFUL/api/health'

