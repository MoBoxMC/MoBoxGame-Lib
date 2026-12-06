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

function Assert-JarEntry([string]$jarPath, [string]$entry) {
    $entries = & jar tf $jarPath
    if ($entries -notcontains $entry) {
        throw "共享 Lib JAR 缺少条目：$entry（$jarPath）"
    }
}

function Assert-NoJarPrefix([string]$jarPath, [string]$prefix) {
    $entries = & jar tf $jarPath
    $matched = $entries | Where-Object { $_.StartsWith($prefix) } | Select-Object -First 1
    if ($matched) {
        throw "共享 Lib JAR 不应包含依赖类：$matched（$jarPath）"
    }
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

    $bungeeJar = Get-ChildItem -LiteralPath (Join-Path $root "bungee\target") -Filter "MoBoxGame-Lib-Bungee-*.jar" | Select-Object -First 1
    $spigotJar = Get-ChildItem -LiteralPath (Join-Path $root "spigot\target") -Filter "MoBoxGame-Lib-Spigot-*.jar" | Select-Object -First 1
    if (-not $bungeeJar -or -not $spigotJar) {
        throw "找不到共享 Lib 插件 JAR"
    }

    Assert-JarEntry $bungeeJar.FullName "bungee.yml"
    Assert-JarEntry $bungeeJar.FullName "org/moboxmc/MoBoxGame/Lib/MoBoxGameLib.class"
    Assert-NoJarPrefix $bungeeJar.FullName "net/md_5/bungee/api/"
    Assert-NoJarPrefix $bungeeJar.FullName "com/google/gson/"
    Assert-NoJarPrefix $bungeeJar.FullName "org/yaml/snakeyaml/"

    Assert-JarEntry $spigotJar.FullName "plugin.yml"
    Assert-JarEntry $spigotJar.FullName "org/moboxmc/MoBoxGame/Lib/MoBoxGameLib.class"
    Assert-NoJarPrefix $spigotJar.FullName "org/bukkit/"
    Assert-NoJarPrefix $spigotJar.FullName "com/google/gson/"
    Assert-NoJarPrefix $spigotJar.FullName "org/yaml/snakeyaml/"

    Write-Host "共享 Lib 插件 JAR 校验通过。"
    Write-Host "构建完成。"
} finally {
    Pop-Location
}
