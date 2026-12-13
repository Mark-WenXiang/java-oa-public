param(
  [switch]$Clean,
  [string]$JdkHome
)

$ErrorActionPreference = 'Stop'
$base = Split-Path -Parent $PSScriptRoot
. (Join-Path $PSScriptRoot 'oa-build-common.ps1')
$layout = Get-OaBuildLayout -BaseDir $base

$jdk = Resolve-OaJdk -JdkHome $JdkHome -BaseDir $base
if (-not $jdk) {
  throw '未找到 JDK 8。请安装 JDK 8，或使用 -JdkHome 指向 JDK 根目录（需包含 bin\javac.exe）。'
}
if ([string]::IsNullOrWhiteSpace($layout.TomcatDir)) {
  throw '未找到 Tomcat。请设置 CATALINA_HOME，或在项目根目录放置 apache-tomcat-*。'
}

$javac = Join-Path $jdk 'bin\javac.exe'
$lib = $layout.LibDir
$lombok = Join-Path $lib 'lombok.jar'
if (-not (Test-Path -LiteralPath $lombok)) {
  throw "缺少 Lombok：$lombok"
}

$javaFiles = @(Get-ChildItem -LiteralPath $layout.SrcDir -Recurse -Filter '*.java' |
  ForEach-Object { $_.FullName })
if ($javaFiles.Count -eq 0) {
  throw "未找到 Java 源码：$($layout.SrcDir)"
}

if (-not (Test-Path -LiteralPath $layout.ClassesDir)) {
  New-Item -ItemType Directory -Path $layout.ClassesDir -Force | Out-Null
}
if ($Clean) {
  Get-ChildItem -LiteralPath $layout.ClassesDir -Recurse -Filter '*.class' -ErrorAction SilentlyContinue |
    Remove-Item -Force
  Write-Host '[build] cleaned class files'
}

$classPathParts = @(Get-ChildItem -LiteralPath $lib -Filter '*.jar' |
  ForEach-Object { $_.FullName })
$classPathParts += @(
  (Join-Path $layout.TomcatDir 'lib\servlet-api.jar'),
  (Join-Path $layout.TomcatDir 'lib\jsp-api.jar'),
  (Join-Path $layout.TomcatDir 'lib\el-api.jar')
)
$classPath = $classPathParts -join ';'

Write-Host "[build] JDK: $jdk"
Write-Host "[build] sources: $($javaFiles.Count)"
& $javac '-encoding' 'UTF-8' '-cp' $classPath '-processorpath' $lombok '-d' $layout.ClassesDir $javaFiles
if ($LASTEXITCODE -ne 0) {
  throw "编译失败，javac 退出码 $LASTEXITCODE"
}

$logback = Join-Path $layout.SrcDir 'logback.xml'
if (Test-Path -LiteralPath $logback) {
  Copy-Item -LiteralPath $logback -Destination $layout.ClassesDir -Force
}

$classCount = @(Get-ChildItem -LiteralPath $layout.ClassesDir -Recurse -Filter '*.class').Count
Write-Host "[build] OK: $classCount classes -> $($layout.ClassesDir)"
