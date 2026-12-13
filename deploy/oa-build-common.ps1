function Resolve-OaJdk {
  param([string]$JdkHome, [string]$BaseDir)

  $candidates = @()
  if ($JdkHome) { $candidates += $JdkHome }
  if ($env:OA_JDK_HOME) { $candidates += $env:OA_JDK_HOME }
  if ($env:JAVA_HOME) { $candidates += $env:JAVA_HOME }
  if ($BaseDir) { $candidates += (Join-Path $BaseDir 'jdk') }
  $candidates += @(
    'C:\Program Files\Eclipse Adoptium\jdk-8*',
    'C:\Program Files\Eclipse Adoptium\jdk-11*',
    'C:\Program Files\Java\jdk1.8*',
    'C:\Program Files\Java\jdk-11*',
    'C:\Program Files\Zulu\zulu-8*',
    'C:\Program Files\Microsoft\jdk-8*',
    'C:\Program Files\Amazon Corretto\jdk1.8*'
  )

  foreach ($candidate in $candidates) {
    if ([string]::IsNullOrWhiteSpace($candidate)) { continue }
    if ($candidate -match '\*') {
      foreach ($dir in @(Get-ChildItem -Path $candidate -Directory -ErrorAction SilentlyContinue)) {
        if (Test-Path (Join-Path $dir.FullName 'bin\javac.exe')) {
          return $dir.FullName
        }
      }
    } elseif (Test-Path (Join-Path $candidate 'bin\javac.exe')) {
      return $candidate
    }
  }
  return $null
}

function Get-OaBuildLayout {
  param([string]$BaseDir)

  $appRoot = Join-Path $BaseDir 'java-oa'
  if (-not (Test-Path -LiteralPath $appRoot)) {
    $appRoot = $BaseDir
  }
  $webRoot = Join-Path $appRoot 'web'
  $tomcat = Get-ChildItem -Path $BaseDir -Directory -Filter 'apache-tomcat-*' -ErrorAction SilentlyContinue |
    Select-Object -First 1
  $tomcatDir = if ($null -ne $tomcat) { $tomcat.FullName } else { [string]$env:CATALINA_HOME }

  return @{
    BaseDir    = $BaseDir
    AppRoot    = $appRoot
    SrcDir     = Join-Path $appRoot 'src'
    TestSrcDir = Join-Path $appRoot 'test\java'
    TestLibDir = Join-Path $appRoot 'test\lib'
    TestOutDir = Join-Path $appRoot 'target\test-classes'
    WebRoot    = $webRoot
    ClassesDir = Join-Path $webRoot 'WEB-INF\classes'
    LibDir     = Join-Path $webRoot 'WEB-INF\lib'
    TomcatDir  = $tomcatDir
  }
}
