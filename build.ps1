param(
    [switch]$SkipTests
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$mvn = Join-Path $root "mvnw.cmd"

Write-Host "==== MoBoxGame-Lib 构建 ===="

if (-not (Test-Path -LiteralPath $mvn)) {
    Write-Host "找不到 Maven Wrapper：$mvn"
    exit 1
}

Push-Location $root
try {
    if ($SkipTests) {
        & $mvn -B clean verify -DskipTests
    } else {
        & $mvn -B clean verify
    }
    if ($LASTEXITCODE -ne 0) {
        Write-Host "构建失败，退出码：$LASTEXITCODE"
        exit $LASTEXITCODE
    }
    Write-Host "构建完成。"
} finally {
    Pop-Location
}