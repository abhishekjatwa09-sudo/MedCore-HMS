
# ============================================================
# MedCore HMS - SAFE ONE STEP LAUNCHER
# Database is NEVER automatically reset or recreated.
# ============================================================

$ErrorActionPreference = "Stop"

$rootDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$backendDir = Join-Path $rootDir "backend"
$jarPath = Join-Path $backendDir "target\smart-hospital-backend-1.0.0-SNAPSHOT.jar"

$securePass = $null
$bstr = [IntPtr]::Zero
$plainPass = $null
$browserJob = $null

try {
    Set-Location $rootDir

    Write-Host ""
    Write-Host "============================================" -ForegroundColor Cyan
    Write-Host "       MedCore Smart Hospital Launcher" -ForegroundColor Cyan
    Write-Host "============================================" -ForegroundColor Cyan

    # 1. Find MySQL
    $mysqlPath = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"

    if (-not (Test-Path $mysqlPath)) {
        $mysqlCommand = Get-Command mysql -ErrorAction SilentlyContinue

        if ($mysqlCommand) {
            $mysqlPath = $mysqlCommand.Source
        }
        else {
            throw "MySQL was not found. Please check MySQL installation."
        }
    }

    # 2. Check port 8080
    $portCheck = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue

    if ($portCheck) {
        throw "Port 8080 is already in use. Stop the old backend with Ctrl+C, then run this launcher again."
    }

    # 3. Ask for MySQL password
    $securePass = Read-Host "Enter your MySQL root password (hidden)" -AsSecureString
    $bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePass)
    $plainPass = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr)

    # 4. Check database without changing it
    $env:MYSQL_PWD = $plainPass

    Write-Host "`n[1/4] Checking MySQL database..." -ForegroundColor Yellow

    $dbExists = & $mysqlPath -u root -N -s -e `
        "SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name = 'smart_hospital_db';"

    if ($LASTEXITCODE -ne 0) {
        throw "MySQL connection failed. Check password and MySQL service."
    }

    if ([int]$dbExists -ne 1) {
        throw "Database smart_hospital_db does not exist. No changes were made."
    }

    # 5. Verify all expected tables
    $tableQuery = @"
SELECT COUNT(*)
FROM information_schema.tables
WHERE table_schema = 'smart_hospital_db'
AND table_name IN (
'roles', 'users', 'departments', 'doctors', 'patients',
'doctor_availability', 'appointments', 'medical_records',
'prescriptions', 'prescription_items', 'bills', 'bill_items',
'payments', 'notifications', 'audit_logs', 'ai_summaries'
);
"@

    $tableCount = & $mysqlPath -u root -N -s -e $tableQuery

    if ($LASTEXITCODE -ne 0) {
        throw "Could not verify database tables."
    }

    if ([int]$tableCount -ne 16) {
        throw "Expected 16 listed tables, but found $tableCount. Database was NOT modified. Please check the schema."
    }

    Write-Host "Database check successful. Existing data is safe." -ForegroundColor Green

    $env:MYSQL_PWD = $null

    # 6. Build latest backend
    Write-Host "`n[2/4] Building latest backend..." -ForegroundColor Yellow

    Push-Location $backendDir
    try {
        & .\mvnw.cmd clean package -DskipTests

        if ($LASTEXITCODE -ne 0) {
            throw "Maven build failed. Check the errors above."
        }
    }
    finally {
        Pop-Location
    }

    if (-not (Test-Path $jarPath)) {
        throw "Latest backend JAR was not found: $jarPath"
    }

    # 7. Set database credentials for Spring Boot
    $env:DB_URL = "jdbc:mysql://localhost:3306/smart_hospital_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
    $env:DB_USERNAME = "root"
    $env:DB_PASSWORD = $plainPass

    # 8. Open browser after backend responds
    $browserJob = Start-Job -ScriptBlock {
        for ($i = 0; $i -lt 60; $i++) {
            Start-Sleep -Seconds 2

            try {
                $response = Invoke-WebRequest `
                    -Uri "http://localhost:8080/" `
                    -UseBasicParsing `
                    -TimeoutSec 3

                if ($response.StatusCode -ge 200 -and $response.StatusCode -lt 500) {
                    Start-Process "http://localhost:8080/"
                    break
                }
            }
            catch {
                # Server is not ready yet
            }
        }
    }

    # 9. Start Spring Boot
    Write-Host "`n[3/4] Starting MedCore HMS..." -ForegroundColor Green
    Write-Host "[4/4] Browser will open when server is ready." -ForegroundColor Cyan
    Write-Host "Dashboard: http://localhost:8080/" -ForegroundColor Cyan
    Write-Host "Press Ctrl+C to stop the server." -ForegroundColor Yellow

    & java -jar $jarPath

    if ($LASTEXITCODE -ne 0) {
        throw "Spring Boot stopped with an error."
    }
}
catch {
    Write-Host "`nLAUNCHER ERROR: $($_.Exception.Message)" -ForegroundColor Red
}
finally {
    if ($browserJob) {
        Stop-Job $browserJob -ErrorAction SilentlyContinue
        Remove-Job $browserJob -Force -ErrorAction SilentlyContinue
    }

    $env:MYSQL_PWD = $null
    $env:DB_PASSWORD = $null
    $env:DB_USERNAME = $null
    $env:DB_URL = $null

    if ($bstr -ne [IntPtr]::Zero) {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
    }

    $plainPass = $null
    $securePass = $null
}
