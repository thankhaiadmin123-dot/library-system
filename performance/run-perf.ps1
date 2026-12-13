param(
    [string]$JMeter = "jmeter.bat",

    [ValidateRange(1, 200)]
    [int[]]$Levels = @(10, 50, 100, 200),

    [ValidateRange(30, 1000)]
    [int]$Iterations = 30
)

$ErrorActionPreference = "Stop"

$base = "http://localhost:8080"

$plan = Join-Path $PSScriptRoot "library-load-test.jmx"
$usersCsv = Join-Path $PSScriptRoot "users.csv"

# Check JMeter
if (-not (Get-Command $JMeter -ErrorAction SilentlyContinue)) {
    throw "JMeter not found. Pass -JMeter with the absolute path to jmeter.bat."
}

if (!(Test-Path $plan) -or !(Test-Path $usersCsv)) {
    throw "Missing library-load-test.jmx or users.csv."
}

# Check backend
$health = Invoke-RestMethod "$base/actuator/health" -TimeoutSec 15

if ($health.status -ne "UP") {
    throw "Backend not ready."
}

# Check test account
$login = @{
    username = "perf200"
    password = "Perf@12345"
} | ConvertTo-Json

$auth = Invoke-RestMethod "$base/api/auth/login" -Method Post -ContentType "application/json" -Body $login -TimeoutSec 15

# Check test books
$books = Invoke-RestMethod "$base/api/books?category=PERF&size=10" -Headers @{
    Authorization = "Bearer $($auth.token)"
} -TimeoutSec 15

if (@($books.content).Count -lt 10) {
    throw "PERF books are missing. Start backend with SEED_PERF=true."
}

# Create new result directory
$stamp = Get-Date -Format "yyyyMMdd_HHmmss_fff"

$output = Join-Path $PSScriptRoot "results/run_$stamp"

New-Item -ItemType Directory -Path $output -Force |
    Out-Null

# Preserve exact plan used
$usedPlan = Join-Path $output "library-load-test.jmx"

$planText = Get-Content -LiteralPath $plan -Raw -Encoding UTF8

$planText = $planText.Replace(
    '<boolProp name="LoopController.continue_forever">true</boolProp>',
    '<boolProp name="LoopController.continue_forever">false</boolProp>'
).Replace(
    '${__P(iterations,5)}',
    '${__P(iterations,30)}'
)

Set-Content -LiteralPath $usedPlan -Value $planText -Encoding UTF8

$summary = @()

$labels = @(
    "T1_Tim_kiem_sach",
    "T2_Dat_muon",
    "T3_Tra_sach"
)

foreach ($n in $Levels) {

    $dir = Join-Path $output "load_$n"

    New-Item -ItemType Directory -Path $dir |
        Out-Null

    $jtl = Join-Path $dir "result.jtl"
    $log = Join-Path $dir "jmeter.log"
    $html = Join-Path $dir "report"

    Write-Host "Running $n users, ramp-up 60s, $Iterations iterations"

    # Execute JMeter in CLI mode
    $jmeterArgs = @(
        "-n",
        "-t", $usedPlan,
        "-Jhost=localhost",
        "-Jport=8080",
        "-Jusers=$n",
        "-Jrampup=60",
        "-Jiterations=$Iterations",
        "-Jthink=1000",
        "-Jcsv=$usersCsv",
        "-Jjmeter.save.saveservice.output_format=csv",
        "-Jjmeter.save.saveservice.print_field_names=true",
        "-Jjmeter.save.saveservice.thread_counts=true",
        "-l", $jtl,
        "-j", $log,
        "-e",
        "-o", $html
    )

    & $JMeter @jmeterArgs

    if ($LASTEXITCODE -ne 0) {
        throw "JMeter execution failed at $n users. See $log."
    }

    # Read actual JTL data
    $all = @(Import-Csv -LiteralPath $jtl)

    $business = @(
        $all | Where-Object {
            $_.label -in $labels
        }
    )

    if (!$business.Count) {
        throw "No business samples in $jtl."
    }

    # Check maximum observed active threads
    $peak = (
        $all |
        ForEach-Object { [int]$_.allThreads } |
        Measure-Object -Maximum
    ).Maximum

    $start = (
        $business |
        ForEach-Object { [long]$_.timeStamp } |
        Measure-Object -Minimum
    ).Minimum

    $end = (
        $business |
        ForEach-Object {
            [long]$_.timeStamp + [long]$_.elapsed
        } |
        Measure-Object -Maximum
    ).Maximum

    $seconds = [Math]::Max(
        ($end - $start) / 1000.0,
        0.001
    )

    $expected = $n * $Iterations

    foreach ($label in $labels) {

        $samples = @(
            $business |
            Where-Object { $_.label -eq $label }
        )

        $count = $samples.Count

        if (!$count) {
            Write-Warning "Missing transaction: $label"

            $summary += [PSCustomObject]@{
                Users = $n
                PeakThreads = $peak
                Transaction = $label
                Samples = 0
                Expected = $expected
                AvgMs = $null
                P95Ms = $null
                P99Ms = $null
                Throughput = $null
                ErrorPercent = $null
                Result = "INCOMPLETE"
            }

            continue
        }

        # Calculate response time
        $times = @(
            $samples |
            ForEach-Object { [int]$_.elapsed } |
            Sort-Object
        )

        $failed = @(
            $samples |
            Where-Object { $_.success -ne "true" }
        ).Count

        $p95 = $times[
            [int][Math]::Ceiling($count * 0.95) - 1
        ]

        $p99 = $times[
            [int][Math]::Ceiling($count * 0.99) - 1
        ]

        $errorPct = 100.0 * $failed / $count

        $result = if (
            $count -ne $expected -or $peak -lt $n
        ) {
            "INCOMPLETE"
        } elseif (
            $p95 -le 2000 -and $errorPct -le 1
        ) {
            "PASS"
        } else {
            "FAIL"
        }

        $summary += [PSCustomObject]@{
            Users = $n
            PeakThreads = $peak
            Transaction = $label
            Samples = $count
            Expected = $expected

            AvgMs = [Math]::Round(
                ($times | Measure-Object -Average).Average,
                2
            )

            P95Ms = $p95
            P99Ms = $p99

            Throughput = [Math]::Round(
                $count / $seconds,
                2
            )

            ErrorPercent = [Math]::Round(
                $errorPct,
                4
            )

            Result = $result
        }
    }

    # Save summary after each load level
    $summary | Export-Csv (
        Join-Path $output "summary.csv"
    ) -NoTypeInformation -Encoding UTF8

    $summary | Format-Table -AutoSize
}

Write-Host "Results: $output"