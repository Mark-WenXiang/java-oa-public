$base = Split-Path -Parent $PSScriptRoot

$webRoot = Join-Path $base 'java-oa\web'
if (-not (Test-Path -LiteralPath $webRoot)) {
  $webRoot = Join-Path $base 'web'
}

$sqlFile = Join-Path $base 'java-oa\sql\attendance.sql'
if (-not (Test-Path -LiteralPath $sqlFile)) {
  $sqlFile = Join-Path $base 'sql\attendance.sql'
}

$migrationDir = Join-Path $base 'java-oa\sql\migration'
if (-not (Test-Path -LiteralPath $migrationDir)) {
  $migrationDir = Join-Path $base 'sql\migration'
}

$jdbcExample = Join-Path $base 'java-oa\jdbc.properties.example'
if (-not (Test-Path -LiteralPath $jdbcExample)) {
  $jdbcExample = Join-Path $base 'jdbc.properties.example'
}

$redisExample = Join-Path $base 'java-oa\src\redis.properties.example'
if (-not (Test-Path -LiteralPath $redisExample)) {
  $redisExample = Join-Path $base 'src\redis.properties.example'
}

$tomcat = Get-ChildItem -Path $base -Directory -Filter 'apache-tomcat-*' -ErrorAction SilentlyContinue |
  Select-Object -First 1
$tomcatDir = if ($null -ne $tomcat) { $tomcat.FullName } else { [string]$env:CATALINA_HOME }

$jreDir = Join-Path $base 'jre'
if (-not (Test-Path -LiteralPath (Join-Path $jreDir 'bin\java.exe'))) {
  $jreDir = [string]$env:JAVA_HOME
}

$mySqlHome = [string]$env:OA_MYSQL_HOME
if ([string]::IsNullOrWhiteSpace($mySqlHome)) {
  $mySqlHome = Join-Path $base 'mysql'
}

$mySqlDir = Join-Path $base 'mysql-oa'
if ($base -match '[^\x00-\x7F]') {
  $sha = [System.Security.Cryptography.SHA256]::Create()
  try {
    $hashBytes = $sha.ComputeHash([Text.Encoding]::UTF8.GetBytes($base.ToLowerInvariant()))
    $hash = ([BitConverter]::ToString($hashBytes) -replace '-', '').Substring(0, 8).ToLowerInvariant()
  } finally {
    $sha.Dispose()
  }
  $publicRoot = [string]$env:PUBLIC
  if ([string]::IsNullOrWhiteSpace($publicRoot)) {
    $publicRoot = 'C:\Users\Public'
  }
  $mySqlDir = Join-Path (Join-Path $publicRoot 'java-oa-local') ('mysql-' + $hash)
}

$config = [ordered]@{
  BaseDir               = $base
  JreDir                = $jreDir
  TomcatDir             = $tomcatDir
  WebRoot               = $webRoot
  ClassesDir            = Join-Path $webRoot 'WEB-INF\classes'
  JdbcExample           = $jdbcExample
  RedisExample          = $redisExample
  SqlFile               = $sqlFile
  MigrationDir          = $migrationDir
  SeedFile              = Join-Path $PSScriptRoot 'seed-demo.sql'

  MySqlHome             = $mySqlHome
  MySqlDir              = $mySqlDir
  MySqlConfig           = Join-Path $mySqlDir 'my.ini'
  MySqlHost             = '127.0.0.1'
  MySqlPort             = 3308
  MySqlRootUser         = 'root'
  MySqlRootPassword     = ''
  MySqlAppDatabase      = 'oa'
  MySqlAppUser          = 'oa'
  MySqlAppPassword      = 'oa123456'

  TomcatPort            = 8081
  TomcatShutdownPort    = 8005
  ContextPath           = '/oa'
  HttpProbePath         = '/oa/index.jsp'
  RedisPort             = 6379

  RunDir                = Join-Path $PSScriptRoot 'run'
  LogDir                = Join-Path $PSScriptRoot 'logs'
  StateFile             = Join-Path $PSScriptRoot 'run\oa-state.json'
  ManagerLog            = Join-Path $PSScriptRoot 'logs\oa-manager.log'

  MySqlStartTimeoutSec  = 60
  TomcatStartTimeoutSec = 60
  MySqlStopTimeoutSec   = 30
  TomcatStopTimeoutSec  = 30
}

$localConfig = Join-Path $PSScriptRoot 'oa-config.local.ps1'
if (Test-Path -LiteralPath $localConfig) {
  $overrides = & $localConfig
  foreach ($key in $overrides.Keys) {
    $config[$key] = $overrides[$key]
  }
}

$config
