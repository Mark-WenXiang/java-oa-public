param([string]$Base,[string]$DbUser,[string]$DbPass,[string]$RedisPass)
$ErrorActionPreference = 'Stop'
$web = Join-Path $Base 'java-oa\web'
if (-not (Test-Path -LiteralPath $web)) {
  $web = Join-Path $Base 'web'
}
$cls = Join-Path $web 'WEB-INF\classes'
if (-not (Test-Path -LiteralPath $cls)) {
  New-Item -ItemType Directory -Path $cls -Force | Out-Null
}

$j = Join-Path $cls 'jdbc.properties'
$c = Get-Content $j -Raw
$c = $c -replace 'username=YOUR_DB_USER', "username=$DbUser"
$c = $c -replace 'password=YOUR_DB_PASSWORD', "password=$DbPass"
Set-Content -Path $j -Value $c -NoNewline -Encoding ASCII
Write-Host "[jdbc] username=$DbUser  (file: $j)"

$r = Join-Path $cls 'redis.properties'
$rc = Get-Content $r -Raw
$rc = [regex]::Replace($rc, '(?m)^redis\.pass=.*$', "redis.pass=$RedisPass")
Set-Content -Path $r -Value $rc -NoNewline -Encoding ASCII
Write-Host "[redis] password length=$($RedisPass.Length)  (file: $r)"
