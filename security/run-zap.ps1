param()
$ErrorActionPreference = "Stop"
$root = Split-Path $PSScriptRoot -Parent
Set-Location $root

$project = "library-zap"
$network = "library-zap_default"
$image = "ghcr.io/zaproxy/zaproxy:stable"

# Only scan dedicated test project.
$id = docker compose -p $project ps -q backend

if ($LASTEXITCODE -ne 0 -or -not $id) {
    throw "Start the library-zap test project first."
}

$health = Invoke-RestMethod `
    "http://localhost:8080/actuator/health" `
    -TimeoutSec 15

if ($health.status -ne "UP") {
    throw "Test backend not ready."
}

$stamp = Get-Date -Format "yyyyMMdd_HHmmss_fff"
$out = Join-Path $PSScriptRoot "zap/out/run_$stamp"

New-Item -ItemType Directory -Path $out -Force | Out-Null

$mount = "${out}:/zap/wrk:rw"

function Invoke-ZapScan {

    param(
        [string]$Name,
        [string[]]$Arguments
    )

    Write-Host "Running $Name ..."

    $previous = $ErrorActionPreference

    try {
        $ErrorActionPreference = "Continue"

        & docker @Arguments 2>&1 |
            Tee-Object -FilePath (Join-Path $out "$Name.log")

        $code = $LASTEXITCODE

    } finally {
        $ErrorActionPreference = $previous
    }

    Add-Content `
        -Path (Join-Path $out "exit-codes.txt") `
        -Value "$Name=$code"

    if ($code -notin @(0, 1, 2)) {
        throw "$Name execution failed (exit $code). Check its log."
    }

    foreach ($ext in @("html", "json")) {

        $report = Join-Path $out "$Name.$ext"

        if (!(Test-Path $report) -or
            (Get-Item $report).Length -eq 0) {

            throw "Missing report: $report"
        }
    }

    Write-Host "$Name completed (exit $code). Review alerts."
}

$common = @(
    "run",
    "--rm",
    "--network", $network,
    "-v", $mount
)

# ==========================================
# 1. BASELINE SCAN
# ==========================================

Invoke-ZapScan -Name "baseline" -Arguments ($common + @(
    $image,
    "zap-baseline.py",
    "-t", "http://frontend",
    "-r", "baseline.html",
    "-J", "baseline.json",
    "-w", "baseline.md"
))

# ==========================================
# 2. AUTHENTICATION
# ==========================================

$body = @{
    username = "member1"
    password = "Member@123"
} | ConvertTo-Json

$auth = Invoke-RestMethod `
    "http://localhost:8080/api/auth/login" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body `
    -TimeoutSec 20

if (!$auth.token) {
    throw "Login did not return a JWT."
}

$headers = @{
    Authorization = "Bearer $($auth.token)"
}

$null = Invoke-RestMethod `
    "http://localhost:8080/api/books?size=1" `
    -Headers $headers `
    -TimeoutSec 15

$env:ZAP_AUTH_HEADER = "Authorization"
$env:ZAP_AUTH_HEADER_VALUE = "Bearer $($auth.token)"
$env:ZAP_AUTH_HEADER_SITE = "backend"

# ==========================================
# 3. AUTHENTICATED API SCAN
# ==========================================

try {

    Invoke-ZapScan -Name "api-auth" -Arguments ($common + @(
        "-e", "ZAP_AUTH_HEADER",
        "-e", "ZAP_AUTH_HEADER_VALUE",
        "-e", "ZAP_AUTH_HEADER_SITE",
        $image,
        "zap-api-scan.py",
        "-t", "http://backend:8080/v3/api-docs",
        "-f", "openapi",
        "-r", "api-auth.html",
        "-J", "api-auth.json"
    ))

} finally {

    Remove-Item Env:ZAP_AUTH_HEADER `
        -ErrorAction SilentlyContinue

    Remove-Item Env:ZAP_AUTH_HEADER_VALUE `
        -ErrorAction SilentlyContinue

    Remove-Item Env:ZAP_AUTH_HEADER_SITE `
        -ErrorAction SilentlyContinue
}

# ==========================================
# 4. GENERATE SUMMARY
# ==========================================

$summary = foreach ($name in @("baseline", "api-auth")) {

    $report = Get-Content `
        (Join-Path $out "$name.json") `
        -Raw | ConvertFrom-Json

    $alerts = @(
        $report.site |
        ForEach-Object { $_.alerts } |
        Where-Object { $_ }
    )

    foreach ($level in @(
        "High",
        "Medium",
        "Low",
        "Informational"
    )) {

        $risk = switch ($level) {

            "High"          { "3" }
            "Medium"        { "2" }
            "Low"           { "1" }
            "Informational" { "0" }
        }

        [PSCustomObject]@{
            Scan = $name
            Risk = $level
            AlertTypes = @(
                $alerts |
                Where-Object {
                    [string]$_.riskcode -eq $risk
                }
            ).Count
        }
    }
}

$summary | Export-Csv `
    (Join-Path $out "summary.csv") `
    -NoTypeInformation `
    -Encoding UTF8

$summary | Format-Table -AutoSize

Write-Host "Reports: $out"