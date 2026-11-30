$ErrorActionPreference = 'Stop'
$compose = Join-Path $PSScriptRoot 'docker-compose.yml'
& docker compose -f $compose config --quiet
if ($LASTEXITCODE -ne 0) { throw 'Configuracion Compose invalida.' }
& docker compose -f $compose up -d --wait --wait-timeout 180
if ($LASTEXITCODE -ne 0) { throw 'MySQL no completo la inicializacion; revise docker compose logs mysql.' }
& (Join-Path $PSScriptRoot 'verificar-bdd.ps1')
