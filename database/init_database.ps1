# Secure Database Initialization Script for Smart Hospital DBMS
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host " Smart Hospital Management System - Database Initializer" -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan

$mysqlPath = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if (-not (Test-Path $mysqlPath)) {
    $mysqlCmd = Get-Command mysql -ErrorAction SilentlyContinue
    if ($mysqlCmd) {
        $mysqlPath = $mysqlCmd.Source
    } else {
        Write-Error "mysql.exe could not be found in standard paths. Please ensure MySQL 8 is installed."
        exit 1
    }
}

Write-Host "MySQL executable found at: $mysqlPath" -ForegroundColor Green
$secPass = Read-Host -Prompt "Enter MySQL root password (input hidden)" -AsSecureString
$bstr = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($secPass)
$plainPass = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr)

$env:MYSQL_PWD = $plainPass
try {
    Write-Host "Executing database/db_setup.sql into MySQL..." -ForegroundColor Yellow
    & $mysqlPath -u root --default-character-set=utf8mb4 -e "source database/db_setup.sql"
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Database 'smart_hospital_db' created and seeded successfully with 16 tables!" -ForegroundColor Green
        & $mysqlPath -u root -e "USE smart_hospital_db; SHOW TABLES;"
    } else {
        Write-Error "Failed to execute db_setup.sql. Exit code: $LASTEXITCODE"
    }
} finally {
    $env:MYSQL_PWD = $null
    [System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
}
