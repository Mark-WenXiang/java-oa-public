param(
  [string]$JdkHome,
  [switch]$SkipBuild
)

$ErrorActionPreference = 'Stop'
$base = Split-Path -Parent $PSScriptRoot
. (Join-Path $PSScriptRoot 'oa-build-common.ps1')
$layout = Get-OaBuildLayout -BaseDir $base

if (-not (Test-Path -LiteralPath $layout.TestSrcDir)) {
  throw "未找到测试源码：$($layout.TestSrcDir)"
}

if (-not $SkipBuild) {
  & (Join-Path $PSScriptRoot 'build.ps1') -JdkHome $JdkHome
}

$jdk = Resolve-OaJdk -JdkHome $JdkHome -BaseDir $base
if (-not $jdk) {
  throw '未找到 JDK 8，无法编译测试。请使用 -JdkHome 指定 JDK 根目录。'
}
$javac = Join-Path $jdk 'bin\javac.exe'
$java = Join-Path $jdk 'bin\java.exe'
$lib = $layout.LibDir
$testLib = $layout.TestLibDir

$junit = Join-Path $testLib 'junit-4.12.jar'
$hamcrest = Join-Path $testLib 'hamcrest-core-1.3.jar'
if (-not (Test-Path -LiteralPath $junit) -or -not (Test-Path -LiteralPath $hamcrest)) {
  throw '缺少测试依赖：test\lib 下需要 junit-4.12.jar 和 hamcrest-core-1.3.jar'
}

if (Test-Path -LiteralPath $layout.TestOutDir) {
  Remove-Item -LiteralPath $layout.TestOutDir -Recurse -Force
}
New-Item -ItemType Directory -Path $layout.TestOutDir -Force | Out-Null

$testFiles = @(Get-ChildItem -LiteralPath $layout.TestSrcDir -Recurse -Filter '*.java' |
  ForEach-Object { $_.FullName })
if ($testFiles.Count -eq 0) {
  throw "未找到测试类：$($layout.TestSrcDir)"
}

$testClassPath = "$($layout.ClassesDir);$lib\*;$testLib\*"
& $javac '-encoding' 'UTF-8' '-cp' $testClassPath '-d' $layout.TestOutDir $testFiles
if ($LASTEXITCODE -ne 0) {
  throw "测试编译失败，javac 退出码 $LASTEXITCODE"
}

$testNames = @(Get-ChildItem -LiteralPath $layout.TestOutDir -Recurse -Filter '*Test.class' |
  ForEach-Object {
    $_.FullName.Substring($layout.TestOutDir.Length + 1).Replace('\', '.').Replace('.class', '')
  })
if ($testNames.Count -eq 0) {
  throw '未发现 *Test.class'
}

Write-Host "[test] running: $($testNames -join ', ')"
& $java '-cp' "$($layout.TestOutDir);$($layout.ClassesDir);$lib\*;$testLib\*" 'org.junit.runner.JUnitCore' $testNames
if ($LASTEXITCODE -ne 0) {
  throw "测试失败，退出码 $LASTEXITCODE"
}
Write-Host "[test] OK: $($testNames.Count) classes"
