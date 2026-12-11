$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$config = Join-Path $root 'backend\src\main\resources\application-local.yml'
if (Test-Path $config) {
    Write-Host 'Local config already exists. Keeping your database settings and secrets.'
    exit 0
}
function New-LocalSecret {
    $bytes = New-Object byte[] 48
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    return [Convert]::ToBase64String($bytes)
}
function As-YamlString([string]$Value) { return ConvertTo-Json -InputObject $Value -Compress }
Write-Host 'Local setup: enter your existing MySQL account. No database is deleted or imported.'
$dbUser = Read-Host 'MySQL username (Enter = root)'
if ([string]::IsNullOrWhiteSpace($dbUser)) { $dbUser = 'root' }
$password = Read-Host 'MySQL password (Enter if empty)' -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($password)
try { $dbPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
$jwtSecret = New-LocalSecret
$qrSecret = New-LocalSecret
$otpPepper = New-LocalSecret
$yaml = @"
spring:
  datasource:
    url: "jdbc:mysql://localhost:3306/coffee_shift_db?serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8"
    username: $(As-YamlString $dbUser)
    password: $(As-YamlString $dbPassword)
jwt:
  secret: $(As-YamlString $jwtSecret)
qr:
  secret: $(As-YamlString $qrSecret)
coffee:
  otp-pepper: $(As-YamlString $otpPepper)
  dev-otp: true
  mail-from: "no-reply@coffeeshop.vn"
"@
$utf8 = New-Object System.Text.UTF8Encoding($false)
[IO.File]::WriteAllText($config, $yaml, $utf8)
$envFile = Join-Path $root 'frontend\.env.local'
if (-not (Test-Path $envFile)) { [IO.File]::WriteAllText($envFile, "VITE_API_URL=/api`n", $utf8) }
Write-Host 'Created application-local.yml with unique random secrets. DEV OTP is enabled for localhost testing.'
Write-Host 'Import the correct SQL file before starting the backend. Read README.md.'
