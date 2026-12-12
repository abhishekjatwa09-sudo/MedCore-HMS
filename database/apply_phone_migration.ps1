# Safe Database Migration Script for Patient Mobile Number Validation
# Checks existing records for duplicates or non-10-digit values before altering schema.
$ErrorActionPreference = "Stop"

$mysqlPath = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if (-not (Test-Path $mysqlPath)) {
    $cmd = Get-Command mysql -ErrorAction SilentlyContinue
    if ($cmd) { $mysqlPath = $cmd.Source }
    else { Write-Error "mysql.exe not found."; exit 1 }
}

$secPass = Read-Host -Prompt "Enter MySQL 'root' password (input hidden)" -AsSecureString
$bstr = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($secPass)
$plainPass = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr)

$env:MYSQL_PWD = $plainPass
try {
    Write-Host "`n[1/3] Checking for invalid mobile numbers in 'patients'..." -ForegroundColor Yellow
    $invalidCount = & $mysqlPath -u root -N -s -D smart_hospital_db -e "SELECT COUNT(*) FROM patients WHERE phone IS NULL OR phone NOT REGEXP '^[0-9]{10}$';"
    if ([int]$invalidCount -gt 0) {
        Write-Host "ABORTED: Found $invalidCount patient record(s) with invalid mobile numbers:" -ForegroundColor Red
        & $mysqlPath -u root -D smart_hospital_db -e "SELECT id, patient_reg_no, full_name, phone FROM patients WHERE phone IS NULL OR phone NOT REGEXP '^[0-9]{10}$';"
        Write-Host "No data was modified or deleted. Please fix these rows manually first." -ForegroundColor Yellow
        exit 1
    }

    Write-Host "[2/3] Checking for duplicate mobile numbers in 'patients'..." -ForegroundColor Yellow
    $dupCount = & $mysqlPath -u root -N -s -D smart_hospital_db -e "SELECT COUNT(*) FROM (SELECT phone FROM patients GROUP BY phone HAVING COUNT(*) > 1) t;"
    if ([int]$dupCount -gt 0) {
        Write-Host "ABORTED: Found $dupCount duplicate mobile number group(s):" -ForegroundColor Red
        & $mysqlPath -u root -D smart_hospital_db -e "SELECT phone, COUNT(*) AS cnt, GROUP_CONCAT(patient_reg_no) AS patients FROM patients GROUP BY phone HAVING COUNT(*) > 1;"
        Write-Host "No data was modified or deleted. Please resolve duplicates manually first." -ForegroundColor Yellow
        exit 1
    }

    Write-Host "[3/3] Applying VARCHAR(10), UNIQUE, and CHECK constraints safely..." -ForegroundColor Yellow
    $hasUk = & $mysqlPath -u root -N -s -D smart_hospital_db -e "SELECT COUNT(*) FROM information_schema.table_constraints WHERE table_schema='smart_hospital_db' AND table_name='patients' AND constraint_name='uk_patients_phone';"
    $hasChk = & $mysqlPath -u root -N -s -D smart_hospital_db -e "SELECT COUNT(*) FROM information_schema.table_constraints WHERE table_schema='smart_hospital_db' AND table_name='patients' AND constraint_name='chk_patients_phone_10_digits';"

    $alterParts = @("MODIFY COLUMN phone VARCHAR(10) NOT NULL")
    if ([int]$hasUk -eq 0) { $alterParts += "ADD CONSTRAINT uk_patients_phone UNIQUE (phone)" }
    if ([int]$hasChk -eq 0) { $alterParts += "ADD CONSTRAINT chk_patients_phone_10_digits CHECK (phone REGEXP '^[0-9]{10}$')" }

    $alterSql = "ALTER TABLE patients " + ($alterParts -join ", ") + ";"
    & $mysqlPath -u root -D smart_hospital_db -e $alterSql
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Migration applied successfully! Verifying constraints on patients.phone:" -ForegroundColor Green
        & $mysqlPath -u root -D smart_hospital_db -e "SHOW CREATE TABLE patients\G"
    }
} finally {
    $env:MYSQL_PWD = $null
    [System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
}
