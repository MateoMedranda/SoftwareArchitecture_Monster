$ErrorActionPreference='Stop'
& docker compose -f (Join-Path $PSScriptRoot 'docker-compose.payara.yml') stop
& docker compose --project-directory (Join-Path (Split-Path -Parent $PSScriptRoot) '03. BDD\Docker') stop

