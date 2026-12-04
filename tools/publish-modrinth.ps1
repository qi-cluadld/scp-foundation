# Publishes SCP Foundation to Modrinth through the Modrinth API.
#
# Requires a Modrinth personal access token with project write permission:
#   $env:MODRINTH_TOKEN = 'mrp_...'
# Optional:
#   -DryRun        print the payloads without sending anything
#   -Slug name     project slug (default scpfoundation; the plain "scp-foundation" slug is taken)
#   -Version x.y.z version to upload (also picks dist/scpfoundation-<version>.jar)
#
# The project icon and gallery screenshots cannot be uploaded through the API; set them in the
# Modrinth web UI after the project exists (see docs/publish/screenshots.md).

param(
    [string]$Slug = 'scpfoundation',
    [string]$Version = '0.1.2',
    [switch]$DryRun
)

$ErrorActionPreference = 'Stop'
# Windows PowerShell 5.1 defaults to old TLS; the Modrinth API needs TLS 1.2+.
try {
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12 -bor [Net.SecurityProtocolType]::Tls11
} catch {
    # newer PowerShell versions ignore this
}
$root = Split-Path -Parent $PSScriptRoot
$publish = Join-Path $root 'docs\publish'
$jar = Join-Path $root "dist\scpfoundation-$Version.jar"
$temp = Join-Path ([System.IO.Path]::GetTempPath()) 'scpfoundation-modrinth'
New-Item -ItemType Directory -Force -Path $temp | Out-Null

if (-not (Test-Path $jar)) {
    throw "Jar not found: $jar (run .\gradlew.bat build first)"
}

$token = $env:MODRINTH_TOKEN
if (-not $token -and -not $DryRun) {
    throw 'MODRINTH_TOKEN is not set. Create a token at https://modrinth.com/settings/personal-access-tokens and set $env:MODRINTH_TOKEN.'
}

$userAgent = 'scpfoundation-publish/1.0 (https://github.com/qi-cluadld/scp-foundation)'
$headers = @{ 'User-Agent' = $userAgent }

function Get-Summary {
    return (Get-Content (Join-Path $publish 'modrinth-summary.txt') -Raw -Encoding utf8).Trim()
}

function Get-Body {
    return (Get-Content (Join-Path $publish 'modrinth-description.md') -Raw -Encoding utf8)
}

function Get-Changelog {
    $path = Join-Path $publish "release-notes-$Version.md"
    if (Test-Path $path) {
        return (Get-Content $path -Raw -Encoding utf8)
    }
    return "SCP Foundation $Version"
}

# 1. Create the project if the slug does not exist yet.
$projectExists = $true
try {
    $null = Invoke-RestMethod -Uri "https://api.modrinth.com/v2/project/$Slug" -Headers $headers -TimeoutSec 30
} catch {
    if ($_.Exception.Response.StatusCode.value__ -eq 404) {
        $projectExists = $false
    } else {
        throw
    }
}

if (-not $projectExists) {
    $project = Get-Content (Join-Path $publish 'modrinth-project.json') -Raw -Encoding utf8 | ConvertFrom-Json
    $project | Add-Member -NotePropertyName description -NotePropertyValue (Get-Summary) -Force
    $project | Add-Member -NotePropertyName body -NotePropertyValue (Get-Body) -Force
    $projectJson = $project | ConvertTo-Json -Depth 8
    $projectFile = Join-Path $temp 'project.json'
    [System.IO.File]::WriteAllText($projectFile, $projectJson, (New-Object System.Text.UTF8Encoding($false)))
    if ($DryRun) {
        Write-Host "[dry-run] would create project $Slug with payload:"
        Write-Host $projectJson
    } else {
        Write-Host "Creating project $Slug ..."
        $response = & curl.exe -sS -X POST 'https://api.modrinth.com/v2/project' `
            -H "Authorization: $token" -H "User-Agent: $userAgent" `
            -H 'Content-Type: application/json' --data-binary "@$projectFile"
        Write-Host $response
        if ($LASTEXITCODE -ne 0) { throw 'Project creation failed' }
    }
} else {
    Write-Host "Project $Slug already exists, skipping creation."
}

# 2. Upload the version.
$versionData = Get-Content (Join-Path $publish 'modrinth-version.json') -Raw -Encoding utf8 | ConvertFrom-Json
$versionData.name = "SCP Foundation $Version"
$versionData.version_number = $Version
$versionData.project_id = $Slug
$versionData | Add-Member -NotePropertyName changelog -NotePropertyValue (Get-Changelog) -Force
$versionJson = $versionData | ConvertTo-Json -Depth 8
$versionFile = Join-Path $temp 'version.json'
[System.IO.File]::WriteAllText($versionFile, $versionJson, (New-Object System.Text.UTF8Encoding($false)))

if ($DryRun) {
    Write-Host "[dry-run] would upload $jar with payload:"
    Write-Host $versionJson
    exit 0
}

Write-Host "Uploading $jar as version $Version ..."
$upload = & curl.exe -sS -X POST 'https://api.modrinth.com/v2/version' `
    -H "Authorization: $token" -H "User-Agent: $userAgent" `
    -F "data=<$versionFile" `
    -F "file=@$jar;type=application/java-archive"
Write-Host $upload
if ($LASTEXITCODE -ne 0) { throw 'Version upload failed' }

Write-Host ''
Write-Host "Done. Project: https://modrinth.com/mod/$Slug"
Write-Host 'Remember to upload the icon and screenshots in the web UI.'
