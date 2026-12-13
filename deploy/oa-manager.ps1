[CmdletBinding()]
param(
  [Parameter(Mandatory = $true)]
  [ValidateSet('Start', 'Stop', 'Restart', 'Status', 'InitDb', 'SeedDemo')]
  [string]$Action
)

$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest

$config = & (Join-Path $PSScriptRoot 'oa-config.ps1')

function Write-OaLog {
  param(
    [string]$Message,
    [ValidateSet('INFO', 'WARN', 'ERROR', 'OK')]
    [string]$Level = 'INFO'
  )

  $line = '{0} [{1}] {2}' -f (Get-Date -Format 'yyyy-MM-dd HH:mm:ss'), $Level, $Message
  Write-Host $line
  if (-not (Test-Path -LiteralPath $config.LogDir)) {
    New-Item -ItemType Directory -Path $config.LogDir -Force | Out-Null
  }
  Add-Content -LiteralPath $config.ManagerLog -Value $line -Encoding UTF8
}

function ConvertTo-OaArgumentString {
  param([string[]]$Values)

  $parts = foreach ($value in $Values) {
    if ($value -match '[\s"]') {
      '"' + ($value -replace '(\\*)"', '$1$1\"' -replace '(\\+)$', '$1$1') + '"'
    } else {
      $value
    }
  }
  return ($parts -join ' ')
}

function Invoke-OaProcess {
  param(
    [Parameter(Mandatory = $true)][string]$FilePath,
    [Parameter(Mandatory = $true)][string]$ArgumentList,
    [string]$WorkingDirectory = $config.BaseDir,
    [int]$TimeoutSec = 30,
    [hashtable]$Environment = @{},
    [string]$StandardInputFile
  )

  $startInfo = New-Object System.Diagnostics.ProcessStartInfo
  $startInfo.FileName = $FilePath
  $startInfo.Arguments = $ArgumentList
  $startInfo.WorkingDirectory = $WorkingDirectory
  $startInfo.UseShellExecute = $false
  $startInfo.CreateNoWindow = $true
  $startInfo.RedirectStandardOutput = $true
  $startInfo.RedirectStandardError = $true
  if ($Environment.ContainsKey('MYSQL_PWD')) {
    $startInfo.EnvironmentVariables['MYSQL_PWD'] = [string]$Environment['MYSQL_PWD']
  }

  if ($StandardInputFile) {
    $startInfo.RedirectStandardInput = $true
  }

  $process = New-Object System.Diagnostics.Process
  $process.StartInfo = $startInfo
  [void]$process.Start()

  $stdoutTask = $process.StandardOutput.ReadToEndAsync()
  $stderrTask = $process.StandardError.ReadToEndAsync()

  if ($StandardInputFile) {
    $process.StandardInput.Write([IO.File]::ReadAllText($StandardInputFile, [Text.Encoding]::UTF8))
    $process.StandardInput.Close()
  }

  if (-not $process.WaitForExit($TimeoutSec * 1000)) {
    $process.Kill()
    $process.WaitForExit()
    throw "Process timed out after ${TimeoutSec}s: $FilePath"
  }

  $stdout = $stdoutTask.Result
  $stderr = $stderrTask.Result
  if ($process.ExitCode -ne 0) {
    $detail = ($stdout + "`n" + $stderr).Trim()
    throw "Process failed with exit code $($process.ExitCode): $FilePath`n$detail"
  }

  return [pscustomobject]@{
    ExitCode = $process.ExitCode
    StdOut   = $stdout
    StdErr   = $stderr
  }
}

function Get-ListenPid {
  param([Parameter(Mandatory = $true)][int]$Port)

  try {
    $connections = @(Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction Stop)
    if ($connections.Count -gt 0) {
      return [int]$connections[0].OwningProcess
    }
  } catch {
    $pattern = '^\s*TCP\s+\S+:{0}\s+\S+\s+LISTENING\s+(\d+)\s*$' -f $Port
    foreach ($line in (netstat -ano)) {
      if ($line -match $pattern) {
        return [int]$Matches[1]
      }
    }
  }
  return 0
}

function Get-ProcessInfo {
  param([int]$ProcessId)

  if ($ProcessId -le 0) {
    return $null
  }
  return Get-CimInstance Win32_Process -Filter "ProcessId=$ProcessId" -ErrorAction SilentlyContinue |
    Select-Object -First 1
}

function Test-OaTomcatProcess {
  param($Process)

  if ($null -eq $Process -or $Process.Name -ne 'java.exe' -or [string]::IsNullOrWhiteSpace($config.TomcatDir)) {
    return $false
  }
  $commandLine = [string]$Process.CommandLine
  return ($commandLine.IndexOf($config.TomcatDir, [StringComparison]::OrdinalIgnoreCase) -ge 0 -and
    $commandLine.IndexOf('org.apache.catalina.startup.Bootstrap', [StringComparison]::OrdinalIgnoreCase) -ge 0)
}

function Test-OaMySqlProcess {
  param($Process)

  if ($null -eq $Process -or $Process.Name -ne 'mysqld.exe' -or [string]::IsNullOrWhiteSpace($config.MySqlDir)) {
    return $false
  }
  $commandLine = [string]$Process.CommandLine
  return ($commandLine.IndexOf($config.MySqlDir, [StringComparison]::OrdinalIgnoreCase) -ge 0 -or
    $commandLine.IndexOf($config.MySqlConfig, [StringComparison]::OrdinalIgnoreCase) -ge 0)
}

function Get-OaProcesses {
  $all = @(Get-CimInstance Win32_Process -ErrorAction SilentlyContinue)
  return @{
    Tomcat = @($all | Where-Object { Test-OaTomcatProcess $_ })
    MySql  = @($all | Where-Object { Test-OaMySqlProcess $_ })
  }
}

function Test-OaHttp {
  try {
    $uri = 'http://127.0.0.1:{0}{1}' -f $config.TomcatPort, $config.HttpProbePath
    $response = Invoke-WebRequest -Uri $uri -UseBasicParsing -TimeoutSec 3
    return ($response.StatusCode -eq 200)
  } catch {
    return $false
  }
}

function Wait-OaCondition {
  param(
    [Parameter(Mandatory = $true)][scriptblock]$Condition,
    [Parameter(Mandatory = $true)][int]$TimeoutSec,
    [Parameter(Mandatory = $true)][string]$Description
  )

  $deadline = (Get-Date).AddSeconds($TimeoutSec)
  while ((Get-Date) -lt $deadline) {
    if (& $Condition) {
      return $true
    }
    Start-Sleep -Milliseconds 500
  }
  Write-OaLog "Timeout waiting for: $Description" 'WARN'
  return $false
}

function Start-OaDetachedProcess {
  param(
    [Parameter(Mandatory = $true)][string]$FilePath,
    [Parameter(Mandatory = $true)][string]$ArgumentList,
    [Parameter(Mandatory = $true)][string]$WorkingDirectory,
    [Parameter(Mandatory = $true)][string]$LogPrefix
  )

  $stdout = Join-Path $config.LogDir "$LogPrefix.stdout.log"
  $stderr = Join-Path $config.LogDir "$LogPrefix.stderr.log"
  return Start-Process -FilePath $FilePath -ArgumentList $ArgumentList `
    -WorkingDirectory $WorkingDirectory -WindowStyle Hidden `
    -RedirectStandardOutput $stdout -RedirectStandardError $stderr -PassThru
}

function Get-MySqlClientBaseArgs {
  param([string]$Database = '')

  $argList = @(
    '--default-character-set=utf8mb4',
    '--protocol=TCP',
    "--host=$($config.MySqlHost)",
    "--port=$($config.MySqlPort)",
    "--user=$($config.MySqlRootUser)",
    '--connect-timeout=5',
    '--batch',
    '--skip-column-names'
  )
  if ($Database) {
    $argList += $Database
  }
  return $argList
}

function Invoke-MySqlScalar {
  param([Parameter(Mandatory = $true)][string]$Sql)

  $mysql = Join-Path $config.MySqlHome 'bin\mysql.exe'
  $argList = Get-MySqlClientBaseArgs
  $argList += @('--execute', $Sql)
  $result = Invoke-OaProcess -FilePath $mysql `
    -ArgumentList (ConvertTo-OaArgumentString $argList) `
    -WorkingDirectory $config.BaseDir -TimeoutSec 15 `
    -Environment @{ MYSQL_PWD = [string]$config.MySqlRootPassword }
  return ($result.StdOut.Trim())
}

function Invoke-MySqlFile {
  param(
    [Parameter(Mandatory = $true)][string]$Database,
    [Parameter(Mandatory = $true)][string]$InputFile
  )

  $mysql = Join-Path $config.MySqlHome 'bin\mysql.exe'
  $argList = Get-MySqlClientBaseArgs -Database $Database
  $startInfo = New-Object System.Diagnostics.ProcessStartInfo
  $startInfo.FileName = $mysql
  $startInfo.Arguments = ConvertTo-OaArgumentString $argList
  $startInfo.WorkingDirectory = $config.BaseDir
  $startInfo.UseShellExecute = $false
  $startInfo.CreateNoWindow = $true
  $startInfo.RedirectStandardInput = $true
  $startInfo.RedirectStandardOutput = $true
  $startInfo.RedirectStandardError = $true
  $startInfo.EnvironmentVariables['MYSQL_PWD'] = [string]$config.MySqlRootPassword

  $process = New-Object System.Diagnostics.Process
  $process.StartInfo = $startInfo
  [void]$process.Start()
  $stdoutTask = $process.StandardOutput.ReadToEndAsync()
  $stderrTask = $process.StandardError.ReadToEndAsync()

  $bytes = [IO.File]::ReadAllBytes($InputFile)
  $process.StandardInput.BaseStream.Write($bytes, 0, $bytes.Length)
  $process.StandardInput.BaseStream.Flush()
  $process.StandardInput.Close()

  if (-not $process.WaitForExit(120000)) {
    $process.Kill()
    $process.WaitForExit()
    throw "MySQL import timed out after 120s: $InputFile"
  }
  $stdout = $stdoutTask.Result
  $stderr = $stderrTask.Result
  if ($process.ExitCode -ne 0) {
    $detail = ($stdout + "`n" + $stderr).Trim()
    throw "MySQL import failed with exit code $($process.ExitCode): $InputFile`n$detail"
  }
}

function Test-OaMySqlReady {
  try {
    $null = Invoke-MySqlScalar 'SELECT 1;'
    return $true
  } catch {
    return $false
  }
}

function Assert-OaConfig {
  if ([string]::IsNullOrWhiteSpace($config.JreDir)) {
    throw 'JRE not found: set JAVA_HOME or place a JRE at jre\bin\java.exe'
  }
  if ([string]::IsNullOrWhiteSpace($config.TomcatDir)) {
    throw 'Tomcat not found: set CATALINA_HOME or place apache-tomcat-* under the project root'
  }
  if ([string]::IsNullOrWhiteSpace($config.MySqlHome)) {
    throw 'MySQL not found: set OA_MYSQL_HOME or edit deploy\oa-config.local.ps1'
  }

  $required = [ordered]@{
    Java            = Join-Path $config.JreDir 'bin\java.exe'
    TomcatBootstrap = Join-Path $config.TomcatDir 'bin\bootstrap.jar'
    TomcatJuli      = Join-Path $config.TomcatDir 'bin\tomcat-juli.jar'
    WebRoot         = $config.WebRoot
    JdbcExample     = $config.JdbcExample
    RedisExample    = $config.RedisExample
    SqlFile         = $config.SqlFile
    MigrationDir    = $config.MigrationDir
    SeedFile        = $config.SeedFile
    MySqlServer     = Join-Path $config.MySqlHome 'bin\mysqld.exe'
    MySqlClient     = Join-Path $config.MySqlHome 'bin\mysql.exe'
    MySqlAdmin      = Join-Path $config.MySqlHome 'bin\mysqladmin.exe'
  }

  foreach ($key in $required.Keys) {
    if (-not (Test-Path -LiteralPath $required[$key])) {
      throw "Required path not found [$key]: $($required[$key])"
    }
  }
  if ($config.MySqlPort -lt 1 -or $config.MySqlPort -gt 65535 -or
      $config.TomcatPort -lt 1 -or $config.TomcatPort -gt 65535) {
    throw 'Invalid port in oa-config.ps1'
  }
}

function Initialize-OaAppConfig {
  if (-not (Test-Path -LiteralPath $config.ClassesDir)) {
    New-Item -ItemType Directory -Path $config.ClassesDir -Force | Out-Null
  }

  $jdbcPath = Join-Path $config.ClassesDir 'jdbc.properties'
  $redisPath = Join-Path $config.ClassesDir 'redis.properties'

  if (-not (Test-Path -LiteralPath $jdbcPath)) {
    Copy-Item -LiteralPath $config.JdbcExample -Destination $jdbcPath -Force
  }
  if (-not (Test-Path -LiteralPath $redisPath)) {
    Copy-Item -LiteralPath $config.RedisExample -Destination $redisPath -Force
  }

  $jdbc = [IO.File]::ReadAllText($jdbcPath)
  $changed = $false
  if ($jdbc -match '(?m)^username=YOUR_DB_USER\s*$') {
    $jdbc = [regex]::Replace($jdbc, '(?m)^username=YOUR_DB_USER\s*$', "username=$($config.MySqlAppUser)")
    $changed = $true
  }
  if ($jdbc -match '(?m)^password=YOUR_DB_PASSWORD\s*$') {
    $jdbc = [regex]::Replace($jdbc, '(?m)^password=YOUR_DB_PASSWORD\s*$', "password=$($config.MySqlAppPassword)")
    $changed = $true
  }
  if ($jdbc -match '(?m)^url=jdbc:mysql://[^:]+:\d+/') {
    $updated = [regex]::Replace($jdbc, '(?m)^(url=jdbc:mysql://[^:]+:)\d+(/.*)$', '${1}' + $config.MySqlPort + '${2}')
  } else {
    $updated = [regex]::Replace($jdbc, '(?m)^(url=jdbc:mysql://[^:/]+)(/.*)$', '${1}:' + $config.MySqlPort + '${2}')
  }
  if ($updated -ne $jdbc) {
    $jdbc = $updated
    $changed = $true
  }
  $portPattern = '(?m)^url=jdbc:mysql://[^/]+:' + [regex]::Escape([string]$config.MySqlPort) + '/'
  if ($jdbc -notmatch $portPattern) {
    throw "jdbc.properties URL does not point to MySQL port $($config.MySqlPort): $jdbcPath"
  }
  if ($changed) {
    Set-Content -LiteralPath $jdbcPath -Value $jdbc -NoNewline -Encoding ASCII
  }

  $redis = [IO.File]::ReadAllText($redisPath)
  if ($redis -notmatch '(?m)^redis\.pass=') {
    Add-Content -LiteralPath $redisPath -Value 'redis.pass=' -Encoding ASCII
  }
  Write-OaLog "Application config ready: $jdbcPath"
}

function Initialize-OaMySqlConfig {
  if (Test-Path -LiteralPath $config.MySqlConfig) {
    return
  }

  New-Item -ItemType Directory -Path $config.MySqlDir -Force | Out-Null
  $basedir = $config.MySqlHome.Replace('\', '/')
  $datadir = (Join-Path $config.MySqlDir 'data').Replace('\', '/')
  $tmpdir = (Join-Path $config.MySqlDir 'tmp').Replace('\', '/')
  $socket = (Join-Path $config.MySqlDir 'tmp\mysql.sock').Replace('\', '/')
  $pidFile = (Join-Path $config.MySqlDir 'tmp\mysqld.pid').Replace('\', '/')
  $errorLog = (Join-Path $config.MySqlDir 'tmp\mysqld.err').Replace('\', '/')

  $ini = @"
[client]
port                    = $($config.MySqlPort)
default-character-set   = utf8mb4

[mysql]
default-character-set   = utf8mb4

[mysqld]
port                    = $($config.MySqlPort)
basedir                 = $basedir
datadir                 = $datadir
tmpdir                  = $tmpdir
socket                  = $socket
pid-file                = $pidFile
log-error               = $errorLog
bind-address            = $($config.MySqlHost)
character-set-server    = utf8mb4
collation-server        = utf8mb4_general_ci
default-time-zone       = '+08:00'
default-authentication-plugin = mysql_native_password
innodb_buffer_pool_size = 128M
max_connections         = 50
table_open_cache        = 200
"@
  $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
  [IO.File]::WriteAllText($config.MySqlConfig, $ini, $utf8NoBom)
  Write-OaLog "Generated MySQL config: $($config.MySqlConfig)"
}

function Initialize-OaMySqlData {
  $dataDir = Join-Path $config.MySqlDir 'data'
  $tmpDir = Join-Path $config.MySqlDir 'tmp'
  New-Item -ItemType Directory -Path $tmpDir -Force | Out-Null

  if (Test-Path -LiteralPath $dataDir) {
    $entries = @(Get-ChildItem -LiteralPath $dataDir -Force)
    $initialized = @($entries | Where-Object { $_.Name -eq 'ibdata1' -or $_.Name -eq 'mysql' }).Count -gt 0
    if ($initialized) {
      return
    }
    if ($entries.Count -gt 0) {
      throw "MySQL data directory exists but is not initialized: $dataDir"
    }
  } else {
    New-Item -ItemType Directory -Path $dataDir -Force | Out-Null
  }

  Write-OaLog 'Initializing isolated MySQL data directory ...'
  $mysqld = Join-Path $config.MySqlHome 'bin\mysqld.exe'
  $argList = @("--defaults-file=$($config.MySqlConfig)", '--initialize-insecure', '--console')
  Invoke-OaProcess -FilePath $mysqld `
    -ArgumentList (ConvertTo-OaArgumentString $argList) `
    -WorkingDirectory $config.MySqlDir -TimeoutSec 180 `
    -Environment @{ MYSQL_PWD = [string]$config.MySqlRootPassword } | Out-Null
}

function Stop-OaMySqlProcess {
  param([Parameter(Mandatory = $true)][int]$ProcessId)

  $process = Get-ProcessInfo -ProcessId $ProcessId
  if ($null -ne $process -and (Test-OaMySqlProcess $process)) {
    Stop-Process -Id $ProcessId -Force -ErrorAction SilentlyContinue
  }
}

function Start-OaMySql {
  $ownerPid = Get-ListenPid -Port $config.MySqlPort
  if ($ownerPid -ne 0) {
    $owner = Get-ProcessInfo -ProcessId $ownerPid
    if (-not (Test-OaMySqlProcess $owner)) {
      throw "MySQL port $($config.MySqlPort) is occupied by non-OA PID $ownerPid"
    }
    if (Test-OaMySqlReady) {
      Write-OaLog "MySQL already healthy, PID $ownerPid"
      return @{ Pid = $ownerPid; Started = $false }
    }

    Write-OaLog "OA MySQL on port $($config.MySqlPort) is unhealthy; restarting it" 'WARN'
    Stop-OaMySqlProcess -ProcessId $ownerPid
    if (-not (Wait-OaCondition { (Get-ListenPid -Port $config.MySqlPort) -eq 0 } 15 'MySQL port release')) {
      throw "Unable to release MySQL port $($config.MySqlPort)"
    }
  }

  $residual = @((Get-OaProcesses).MySql)
  foreach ($process in $residual) {
    Write-OaLog "Removing residual OA MySQL PID $($process.ProcessId)" 'WARN'
    Stop-OaMySqlProcess -ProcessId $process.ProcessId
  }
  if ($residual.Count -gt 0) {
    Start-Sleep -Milliseconds 500
  }

  Initialize-OaMySqlConfig
  Initialize-OaMySqlData
  $mysqld = Join-Path $config.MySqlHome 'bin\mysqld.exe'
  $argList = @("--defaults-file=$($config.MySqlConfig)", '--console')
  $process = Start-OaDetachedProcess -FilePath $mysqld `
    -ArgumentList (ConvertTo-OaArgumentString $argList) `
    -WorkingDirectory $config.MySqlDir -LogPrefix 'mysqld'
  $launcherPid = $process.Id
  Write-OaLog "MySQL launcher started, PID $launcherPid, port $($config.MySqlPort)"

  $ready = Wait-OaCondition {
    $current = Get-ProcessInfo -ProcessId $launcherPid
    $null -ne $current -and (Test-OaMySqlReady)
  } $config.MySqlStartTimeoutSec 'MySQL readiness'
  if (-not $ready) {
    Stop-OaMySql -StatePid $launcherPid
    $errorLog = Join-Path $config.LogDir 'mysqld.stderr.log'
    throw "MySQL failed to become ready; see $errorLog"
  }

  $serverPid = Get-ListenPid -Port $config.MySqlPort
  if ($serverPid -eq 0) {
    Stop-OaMySql -StatePid $launcherPid
    throw 'MySQL is ready but no listening PID was found'
  }
  Write-OaLog "MySQL server listening, PID $serverPid"
  return @{ Pid = $serverPid; Started = $true }
}

function Get-OaDatabaseSettings {
  $jdbcPath = Join-Path $config.ClassesDir 'jdbc.properties'
  $content = [IO.File]::ReadAllText($jdbcPath)
  $urlMatch = [regex]::Match($content, '(?m)^url=jdbc:mysql://[^/\r\n]+/([^?\r\n]+)')
  $userMatch = [regex]::Match($content, '(?m)^username=([^\r\n]*)')
  $passwordMatch = [regex]::Match($content, '(?m)^password=([^\r\n]*)')
  if (-not $urlMatch.Success -or -not $userMatch.Success -or -not $passwordMatch.Success) {
    throw "Unable to read database settings from $jdbcPath"
  }
  return @{
    Database = $urlMatch.Groups[1].Value
    User     = $userMatch.Groups[1].Value
    Password = $passwordMatch.Groups[1].Value
  }
}

function Apply-OaMigrations {
  param([Parameter(Mandatory = $true)][string]$Database)

  $files = @(Get-ChildItem -LiteralPath $config.MigrationDir -Filter '*.sql' -ErrorAction SilentlyContinue |
    Sort-Object Name)
  foreach ($file in $files) {
    Write-OaLog "Applying migration: $($file.Name)"
    Invoke-MySqlFile -Database $Database -InputFile $file.FullName
  }
}

function Initialize-OaDatabase {
  $settings = Get-OaDatabaseSettings
  $database = $settings.Database.Replace('`', '``')
  $databaseLiteral = $settings.Database.Replace("'", "''")
  $appUser = $settings.User.Replace("'", "''")
  $appPassword = $settings.Password.Replace("'", "''")

  $setupSql = @"
CREATE DATABASE IF NOT EXISTS ``$database`` CHARACTER SET utf8 COLLATE utf8_general_ci;
CREATE USER IF NOT EXISTS '$appUser'@'localhost' IDENTIFIED BY '$appPassword';
ALTER USER '$appUser'@'localhost' IDENTIFIED BY '$appPassword';
GRANT ALL PRIVILEGES ON ``$database``.* TO '$appUser'@'localhost';
FLUSH PRIVILEGES;
"@
  Invoke-MySqlScalar -Sql $setupSql | Out-Null

  $tableCount = [int](Invoke-MySqlScalar -Sql "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='$databaseLiteral' AND table_name IN ('login','user');")
  if ($tableCount -lt 2) {
    $totalTables = [int](Invoke-MySqlScalar -Sql "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='$databaseLiteral';")
    if ($totalTables -gt 0) {
      throw "Database '$($settings.Database)' contains $totalTables table(s) but core tables are missing; refusing to overwrite existing data"
    }
    Write-OaLog 'Empty database detected; importing attendance.sql ...'
    Invoke-MySqlFile -Database $settings.Database -InputFile $config.SqlFile
  }

  Apply-OaMigrations -Database $settings.Database

  $adminCount = [int](Invoke-MySqlScalar -Sql "SELECT COUNT(*) FROM ``$database``.``login`` WHERE userid='admin';")
  if ($adminCount -eq 0) {
    Write-OaLog 'Admin account missing; applying demo seed ...'
    Invoke-MySqlFile -Database $settings.Database -InputFile $config.SeedFile
  }
  Write-OaLog "Database '$($settings.Database)' is ready"
}

function Initialize-OaContext {
  $contextDir = Join-Path $config.TomcatDir 'conf\Catalina\localhost'
  New-Item -ItemType Directory -Path $contextDir -Force | Out-Null
  $xml = '<Context docBase="{0}" path="{1}" reloadable="true" />' -f $config.WebRoot, $config.ContextPath
  $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
  [IO.File]::WriteAllText((Join-Path $contextDir 'oa.xml'), $xml, $utf8NoBom)
}

function Clear-OaTomcatCache {
  $work = Join-Path $config.TomcatDir 'work\Catalina\localhost\oa'
  if (Test-Path -LiteralPath $work) {
    Remove-Item -LiteralPath $work -Recurse -Force -ErrorAction SilentlyContinue
  }
  $temp = Join-Path $config.TomcatDir 'temp'
  if (Test-Path -LiteralPath $temp) {
    Get-ChildItem -LiteralPath $temp -Force -ErrorAction SilentlyContinue |
      Remove-Item -Recurse -Force -ErrorAction SilentlyContinue
  }
}

function Get-OaTomcatArguments {
  param([string]$Command)

  $java = Join-Path $config.JreDir 'bin\java.exe'
  $bootstrap = Join-Path $config.TomcatDir 'bin\bootstrap.jar'
  $juli = Join-Path $config.TomcatDir 'bin\tomcat-juli.jar'
  $temp = Join-Path $config.TomcatDir 'temp'
  return @(
    "-Dcatalina.home=$($config.TomcatDir)",
    "-Dcatalina.base=$($config.TomcatDir)",
    "-Djava.io.tmpdir=$temp",
    '-Djava.util.logging.manager=org.apache.juli.ClassLoaderManager',
    '-Dfile.encoding=UTF-8',
    '-Djava.awt.headless=true',
    '-Doa.instance=local',
    '-classpath',
    "$bootstrap;$juli",
    'org.apache.catalina.startup.Bootstrap',
    $Command
  )
}

function Stop-OaTomcatProcess {
  param([Parameter(Mandatory = $true)][int]$ProcessId)

  $process = Get-ProcessInfo -ProcessId $ProcessId
  if ($null -ne $process -and (Test-OaTomcatProcess $process)) {
    Stop-Process -Id $ProcessId -Force -ErrorAction SilentlyContinue
  }
}

function Start-OaTomcat {
  $ownerPid = Get-ListenPid -Port $config.TomcatPort
  if ($ownerPid -ne 0) {
    $owner = Get-ProcessInfo -ProcessId $ownerPid
    if (-not (Test-OaTomcatProcess $owner)) {
      throw "Tomcat port $($config.TomcatPort) is occupied by non-OA PID $ownerPid"
    }
    if (Test-OaHttp) {
      Write-OaLog "Tomcat already healthy, PID $ownerPid"
      return @{ Pid = $ownerPid; Started = $false }
    }

    Write-OaLog "OA Tomcat on port $($config.TomcatPort) is unhealthy; restarting it" 'WARN'
    Stop-OaTomcatProcess -ProcessId $ownerPid
    if (-not (Wait-OaCondition { (Get-ListenPid -Port $config.TomcatPort) -eq 0 } 15 'Tomcat port release')) {
      throw "Unable to release Tomcat port $($config.TomcatPort)"
    }
  }

  $residual = @((Get-OaProcesses).Tomcat)
  foreach ($process in $residual) {
    Write-OaLog "Removing residual OA Tomcat PID $($process.ProcessId)" 'WARN'
    Stop-OaTomcatProcess -ProcessId $process.ProcessId
  }
  if ($residual.Count -gt 0) {
    Start-Sleep -Milliseconds 500
  }

  Initialize-OaContext
  Clear-OaTomcatCache
  $java = Join-Path $config.JreDir 'bin\java.exe'
  $argList = Get-OaTomcatArguments -Command 'start'
  $process = Start-OaDetachedProcess -FilePath $java `
    -ArgumentList (ConvertTo-OaArgumentString $argList) `
    -WorkingDirectory (Join-Path $config.TomcatDir 'bin') -LogPrefix 'tomcat'
  $startedPid = $process.Id
  Write-OaLog "Tomcat started, PID $startedPid, port $($config.TomcatPort)"

  $ready = Wait-OaCondition {
    $current = Get-ProcessInfo -ProcessId $startedPid
    $null -ne $current -and (Get-ListenPid -Port $config.TomcatPort) -eq $startedPid -and (Test-OaHttp)
  } $config.TomcatStartTimeoutSec 'Tomcat HTTP readiness'
  if (-not $ready) {
    Stop-OaTomcatProcess -ProcessId $startedPid
    $errorLog = Join-Path $config.LogDir 'tomcat.stderr.log'
    throw "Tomcat failed to become ready; see $errorLog"
  }
  return @{ Pid = $startedPid; Started = $true }
}

function Stop-OaTomcat {
  param([int]$StatePid = 0)

  $targets = @{}
  if ($StatePid -gt 0) {
    $stateProcess = Get-ProcessInfo -ProcessId $StatePid
    if ($null -ne $stateProcess -and (Test-OaTomcatProcess $stateProcess)) {
      $targets[$StatePid] = $true
    }
  }
  $ownerPid = Get-ListenPid -Port $config.TomcatPort
  if ($ownerPid -ne 0) {
    $owner = Get-ProcessInfo -ProcessId $ownerPid
    if (Test-OaTomcatProcess $owner) {
      $targets[$ownerPid] = $true
    }
  }
  foreach ($process in @((Get-OaProcesses).Tomcat)) {
    $targets[[int]$process.ProcessId] = $true
  }

  if ($targets.Count -eq 0) {
    Write-OaLog 'Tomcat is not running'
    return
  }

  $firstPid = @($targets.Keys)[0]
  $shutdownOwner = Get-ListenPid -Port $config.TomcatShutdownPort
  if ($shutdownOwner -ne 0 -and $targets.ContainsKey($shutdownOwner)) {
    Write-OaLog "Stopping Tomcat gracefully, PID $firstPid ..."
    $java = Join-Path $config.JreDir 'bin\java.exe'
    $argList = Get-OaTomcatArguments -Command 'stop'
    try {
      Invoke-OaProcess -FilePath $java `
        -ArgumentList (ConvertTo-OaArgumentString $argList) `
        -WorkingDirectory (Join-Path $config.TomcatDir 'bin') -TimeoutSec 15 | Out-Null
    } catch {
      Write-OaLog "Graceful Tomcat stop failed: $($_.Exception.Message)" 'WARN'
    }
  } else {
    Write-OaLog "Shutdown port $($config.TomcatShutdownPort) is not owned by this OA Tomcat; skipping graceful stop" 'WARN'
  }

  $stopped = Wait-OaCondition {
    $portFree = (Get-ListenPid -Port $config.TomcatPort) -eq 0
    $alive = $false
    foreach ($targetPid in $targets.Keys) {
      $target = Get-ProcessInfo -ProcessId $targetPid
      if ($null -ne $target -and (Test-OaTomcatProcess $target)) {
        $alive = $true
      }
    }
    $portFree -and -not $alive
  } $config.TomcatStopTimeoutSec 'Tomcat shutdown'

  if (-not $stopped) {
    foreach ($targetPid in @($targets.Keys)) {
      Write-OaLog "Force-killing OA Tomcat PID $targetPid" 'WARN'
      Stop-OaTomcatProcess -ProcessId $targetPid
    }
  }

  foreach ($process in @((Get-OaProcesses).Tomcat)) {
    Write-OaLog "Cleaning residual OA Tomcat PID $($process.ProcessId)" 'WARN'
    Stop-OaTomcatProcess -ProcessId $process.ProcessId
  }

  $verified = Wait-OaCondition {
    (Get-ListenPid -Port $config.TomcatPort) -eq 0 -and @((Get-OaProcesses).Tomcat).Count -eq 0
  } 10 'Tomcat residue verification'
  if (-not $verified) {
    throw "Tomcat residue remains on port $($config.TomcatPort)"
  }
  Write-OaLog 'Tomcat stopped and no OA Tomcat process remains' 'OK'
}

function Stop-OaMySql {
  param([int]$StatePid = 0)

  $targets = @{}
  if ($StatePid -gt 0) {
    $stateProcess = Get-ProcessInfo -ProcessId $StatePid
    if ($null -ne $stateProcess -and (Test-OaMySqlProcess $stateProcess)) {
      $targets[$StatePid] = $true
    }
  }
  $ownerPid = Get-ListenPid -Port $config.MySqlPort
  if ($ownerPid -ne 0) {
    $owner = Get-ProcessInfo -ProcessId $ownerPid
    if (Test-OaMySqlProcess $owner) {
      $targets[$ownerPid] = $true
    }
  }
  foreach ($process in @((Get-OaProcesses).MySql)) {
    $targets[[int]$process.ProcessId] = $true
  }

  if ($targets.Count -eq 0) {
    Write-OaLog 'MySQL is not running'
    return
  }

  Write-OaLog 'Stopping MySQL gracefully ...'
  $mysqladmin = Join-Path $config.MySqlHome 'bin\mysqladmin.exe'
  $argList = @(
    '--protocol=TCP',
    "--host=$($config.MySqlHost)",
    "--port=$($config.MySqlPort)",
    "--user=$($config.MySqlRootUser)",
    '--connect-timeout=5',
    'shutdown'
  )
  try {
    Invoke-OaProcess -FilePath $mysqladmin `
      -ArgumentList (ConvertTo-OaArgumentString $argList) `
      -WorkingDirectory $config.BaseDir -TimeoutSec 20 `
      -Environment @{ MYSQL_PWD = [string]$config.MySqlRootPassword } | Out-Null
  } catch {
    Write-OaLog "Graceful MySQL stop failed: $($_.Exception.Message)" 'WARN'
  }

  $stopped = Wait-OaCondition {
    $portFree = (Get-ListenPid -Port $config.MySqlPort) -eq 0
    $alive = $false
    foreach ($targetPid in $targets.Keys) {
      $target = Get-ProcessInfo -ProcessId $targetPid
      if ($null -ne $target -and (Test-OaMySqlProcess $target)) {
        $alive = $true
      }
    }
    $portFree -and -not $alive
  } $config.MySqlStopTimeoutSec 'MySQL shutdown'

  if (-not $stopped) {
    foreach ($targetPid in @($targets.Keys)) {
      Write-OaLog "Force-killing OA MySQL PID $targetPid" 'WARN'
      Stop-OaMySqlProcess -ProcessId $targetPid
    }
  }

  foreach ($process in @((Get-OaProcesses).MySql)) {
    Write-OaLog "Cleaning residual OA MySQL PID $($process.ProcessId)" 'WARN'
    Stop-OaMySqlProcess -ProcessId $process.ProcessId
  }

  $verified = Wait-OaCondition {
    (Get-ListenPid -Port $config.MySqlPort) -eq 0 -and @((Get-OaProcesses).MySql).Count -eq 0
  } 10 'MySQL residue verification'
  if (-not $verified) {
    throw "MySQL residue remains on port $($config.MySqlPort)"
  }
  Write-OaLog 'MySQL stopped and no OA MySQL process remains' 'OK'
}

function Read-OaState {
  if (-not (Test-Path -LiteralPath $config.StateFile)) {
    return $null
  }
  try {
    return Get-Content -LiteralPath $config.StateFile -Raw | ConvertFrom-Json
  } catch {
    Write-OaLog "Ignoring invalid state file: $($_.Exception.Message)" 'WARN'
    return $null
  }
}

function Get-StatePid {
  param($State, [string]$Name)

  if ($null -eq $State) {
    return 0
  }
  $property = $State.PSObject.Properties[$Name]
  if ($null -eq $property) {
    return 0
  }
  return [int]$property.Value
}

function Write-OaState {
  param([int]$TomcatPid, [int]$MySqlPid)

  New-Item -ItemType Directory -Path $config.RunDir -Force | Out-Null
  $state = [ordered]@{
    Version       = 1
    BaseDir       = $config.BaseDir
    TomcatDir     = $config.TomcatDir
    MySqlDir      = $config.MySqlDir
    TomcatPid     = $TomcatPid
    MySqlPid      = $MySqlPid
    TomcatPort    = $config.TomcatPort
    MySqlPort     = $config.MySqlPort
    TomcatStarted = (Get-Date).ToString('o')
    MySqlStarted  = (Get-Date).ToString('o')
  }
  Set-Content -LiteralPath $config.StateFile -Value ($state | ConvertTo-Json) -Encoding UTF8
  Set-Content -LiteralPath (Join-Path $config.RunDir 'oa.pid') -Value $TomcatPid -Encoding ASCII
}

function Clear-OaRuntimeResidue {
  param([switch]$KeepState)

  Clear-OaTomcatCache
  $mysqlPidFile = Join-Path $config.MySqlDir 'tmp\mysqld.pid'
  Remove-Item -LiteralPath $mysqlPidFile -Force -ErrorAction SilentlyContinue
  $legacyPid = Join-Path $PSScriptRoot 'oa.pid'
  Remove-Item -LiteralPath $legacyPid -Force -ErrorAction SilentlyContinue
  if (-not $KeepState) {
    Remove-Item -LiteralPath $config.StateFile -Force -ErrorAction SilentlyContinue
    Remove-Item -LiteralPath (Join-Path $config.RunDir 'oa.pid') -Force -ErrorAction SilentlyContinue
  }
  if (Test-Path -LiteralPath $config.RunDir) {
    $remaining = @(Get-ChildItem -LiteralPath $config.RunDir -Force)
    if ($remaining.Count -eq 0) {
      Remove-Item -LiteralPath $config.RunDir -Force -ErrorAction SilentlyContinue
    }
  }
  Write-OaLog 'Runtime cache and stale PID files cleaned'
}

function Invoke-OaStart {
  $startedMySqlPid = 0
  $startedTomcatPid = 0
  try {
    Assert-OaConfig
    Initialize-OaAppConfig

    $mysql = Start-OaMySql
    if ($mysql.Started) {
      $startedMySqlPid = [int]$mysql.Pid
    }
    Initialize-OaDatabase

    $tomcat = Start-OaTomcat
    if ($tomcat.Started) {
      $startedTomcatPid = [int]$tomcat.Pid
    }

    Write-OaState -TomcatPid ([int]$tomcat.Pid) -MySqlPid ([int]$mysql.Pid)
    if (-not (Test-OaHttp)) {
      throw "Final HTTP verification failed: http://127.0.0.1:$($config.TomcatPort)$($config.HttpProbePath)"
    }

    Write-OaLog "OA started successfully" 'OK'
    Write-OaLog "URL: http://localhost:$($config.TomcatPort)$($config.ContextPath)/index.jsp  Login: admin / 123456" 'OK'
    if ((Get-ListenPid -Port $config.RedisPort) -eq 0) {
      Write-OaLog "Redis is not running on $($config.RedisPort); login works in fail-open mode, SMS features are unavailable" 'WARN'
    }
  } catch {
    if ($startedTomcatPid -gt 0) {
      Stop-OaTomcat -StatePid $startedTomcatPid
    }
    if ($startedMySqlPid -gt 0) {
      Stop-OaMySql -StatePid $startedMySqlPid
    }
    Clear-OaRuntimeResidue
    throw
  }
}

function Invoke-OaStop {
  $state = Read-OaState
  $tomcatPid = Get-StatePid -State $state -Name 'TomcatPid'
  $mysqlPid = Get-StatePid -State $state -Name 'MySqlPid'
  $errors = @()

  try {
    Stop-OaTomcat -StatePid $tomcatPid
  } catch {
    $errors += $_.Exception.Message
    Write-OaLog $_.Exception.Message 'ERROR'
  }
  try {
    Stop-OaMySql -StatePid $mysqlPid
  } catch {
    $errors += $_.Exception.Message
    Write-OaLog $_.Exception.Message 'ERROR'
  }

  Clear-OaRuntimeResidue -KeepState:($errors.Count -gt 0)

  $processes = Get-OaProcesses
  $tomcatPortFree = (Get-ListenPid -Port $config.TomcatPort) -eq 0
  $mysqlPortFree = (Get-ListenPid -Port $config.MySqlPort) -eq 0
  if ($errors.Count -gt 0 -or $processes.Tomcat.Count -gt 0 -or $processes.MySql.Count -gt 0 -or
      -not $tomcatPortFree -or -not $mysqlPortFree) {
    $summary = "Stop verification failed: TomcatProcesses=$($processes.Tomcat.Count), MySqlProcesses=$($processes.MySql.Count), TomcatPortFree=$tomcatPortFree, MySqlPortFree=$mysqlPortFree"
    if ($errors.Count -gt 0) {
      $summary += '; ' + ($errors -join '; ')
    }
    throw $summary
  }

  Write-OaLog "OA stopped cleanly: ports $($config.TomcatPort)/$($config.MySqlPort) released, no OA process or PID residue" 'OK'
}

function Invoke-OaSeedDemo {
  Assert-OaConfig
  Initialize-OaAppConfig
  $mysql = Start-OaMySql
  Initialize-OaDatabase

  $settings = Get-OaDatabaseSettings
  $seedFile = Join-Path $PSScriptRoot 'seed-business.sql'
  if (-not (Test-Path -LiteralPath $seedFile)) {
    throw "Business seed file not found: $seedFile"
  }

  $seedDatabase = $settings.Database
  if ([string]::IsNullOrWhiteSpace($seedDatabase)) {
    $seedDatabase = $config.MySqlAppDatabase
  }
  Write-OaLog "Seeding demo business data into database [$seedDatabase] ..."
  Invoke-MySqlFile -Database $seedDatabase -InputFile $seedFile

  Write-OaLog 'Demo business data seeded successfully' 'OK'
  Write-OaLog "MySQL PID $($mysql.Pid) kept running; start the app with 一键部署.bat or stop it with 一键关闭.bat" 'INFO'
}

function Invoke-OaStatus {
  $state = Read-OaState
  $processes = Get-OaProcesses
  $tomcatOwner = Get-ListenPid -Port $config.TomcatPort
  $mysqlOwner = Get-ListenPid -Port $config.MySqlPort
  $httpOk = Test-OaHttp
  $mysqlOk = Test-OaMySqlReady
  $redisRunning = (Get-ListenPid -Port $config.RedisPort) -ne 0

  Write-OaLog "Tomcat: port=$($config.TomcatPort), ownerPID=$tomcatOwner, HTTP=$httpOk, statePID=$(Get-StatePid -State $state -Name 'TomcatPid')"
  Write-OaLog "MySQL: port=$($config.MySqlPort), ownerPID=$mysqlOwner, ready=$mysqlOk, statePID=$(Get-StatePid -State $state -Name 'MySqlPid')"
  Write-OaLog "Redis: running=$redisRunning (optional)"
  Write-OaLog "Residual OA processes: Tomcat=$($processes.Tomcat.Count), MySQL=$($processes.MySql.Count)"
  if (-not ($httpOk -and $mysqlOk -and $processes.Tomcat.Count -eq 1 -and $processes.MySql.Count -eq 1)) {
    exit 1
  }
}

$mutex = New-Object System.Threading.Mutex($false, 'Local\JavaOALocalManager')
$locked = $false
try {
  try {
    $locked = $mutex.WaitOne(0)
  } catch [System.Threading.AbandonedMutexException] {
    $locked = $true
  }
  if (-not $locked) {
    Write-OaLog 'Another OA start/stop operation is in progress' 'ERROR'
    exit 3
  }

  switch ($Action) {
    'Start' { Invoke-OaStart }
    'Stop' { Invoke-OaStop }
    'Restart' {
      Invoke-OaStop
      Invoke-OaStart
    }
    'Status' { Invoke-OaStatus }
    'SeedDemo' { Invoke-OaSeedDemo }
    'InitDb' {
      Assert-OaConfig
      Initialize-OaAppConfig
      $mysql = Start-OaMySql
      Initialize-OaDatabase
      Write-OaLog "Database initialization complete (MySQL PID $($mysql.Pid))" 'OK'
    }
  }
  exit 0
} catch {
  Write-OaLog $_.Exception.Message 'ERROR'
  exit 1
} finally {
  if ($locked) {
    $mutex.ReleaseMutex()
  }
  $mutex.Dispose()
}
