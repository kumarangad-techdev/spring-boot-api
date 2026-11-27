$ErrorActionPreference = "Stop"

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    throw "Docker Desktop is required. Start Docker Desktop, then run this script again."
}

Set-Location (Join-Path $PSScriptRoot "..")
docker compose up --build
