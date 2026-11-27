$ErrorActionPreference = "Stop"

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    throw "Docker Desktop is required to stop the demo stack."
}

Set-Location (Join-Path $PSScriptRoot "..")
docker compose down
