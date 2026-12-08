param([string]$Container = 'eurekabank_rest_mysql')
& (Join-Path $PSScriptRoot 'verificar-taller.ps1') -Container $Container
