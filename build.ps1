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

function Assert-OnlyLibResources([string]$jarPath) {
    $entries = & jar tf $jarPath
    $foreign = $entries | Where-Object { $_.StartsWith("moboxgame/") -and -not $_.EndsWith("/") -and -not $_.StartsWith("moboxgame/lib/") } | Select-Object -First 1
    if ($foreign) {
        throw "共享 Lib JAR 不应包含子插件资源：$foreign（$jarPath）"
    }
}

function Assert-RelocatedSnakeYaml([string]$jarPath) {
    $output = & javap -classpath $jarPath -verbose org.moboxmc.MoBoxGame.Lib.Config.YamlSupport 2>&1 | Out-String
    if ($LASTEXITCODE -ne 0) {
        throw "javap 检查失败：$jarPath"
    }
    if ($output -notmatch 'org/moboxmc/MoBoxGame/Lib/Shaded/SnakeYaml') {
        throw "SnakeYAML 未重定位到 Lib 私有命名空间：$jarPath"
    }
    if ($output -match 'org/yaml/snakeyaml') {
        throw "YamlSupport 仍引用原始 SnakeYAML 命名空间：$jarPath"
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
    Assert-JarEntry $bungeeJar.FullName "moboxgame/lib/config.yml"
    Assert-JarEntry $bungeeJar.FullName "moboxgame/lib/messages.yml"
    Assert-OnlyLibResources $bungeeJar.FullName
    Assert-NoJarPrefix $bungeeJar.FullName "net/md_5/bungee/api/"
    Assert-NoJarPrefix $bungeeJar.FullName "com/google/gson/"
    Assert-JarEntry $bungeeJar.FullName "org/moboxmc/MoBoxGame/Lib/Shaded/SnakeYaml/Yaml.class"
    Assert-JarEntry $bungeeJar.FullName "org/moboxmc/MoBoxGame/Lib/Shaded/SnakeYaml/constructor/SafeConstructor.class"
    Assert-NoJarPrefix $bungeeJar.FullName "org/yaml/snakeyaml/"
    Assert-RelocatedSnakeYaml $bungeeJar.FullName

    Assert-JarEntry $spigotJar.FullName "plugin.yml"
    Assert-JarEntry $spigotJar.FullName "org/moboxmc/MoBoxGame/Lib/MoBoxGameLib.class"
    Assert-JarEntry $spigotJar.FullName "moboxgame/lib/config.yml"
    Assert-JarEntry $spigotJar.FullName "moboxgame/lib/messages.yml"
    Assert-OnlyLibResources $spigotJar.FullName
    Assert-NoJarPrefix $spigotJar.FullName "org/bukkit/"
    Assert-NoJarPrefix $spigotJar.FullName "com/google/gson/"
    Assert-JarEntry $spigotJar.FullName "org/moboxmc/MoBoxGame/Lib/Shaded/SnakeYaml/Yaml.class"
    Assert-JarEntry $spigotJar.FullName "org/moboxmc/MoBoxGame/Lib/Shaded/SnakeYaml/constructor/SafeConstructor.class"
    Assert-NoJarPrefix $spigotJar.FullName "org/yaml/snakeyaml/"
    Assert-RelocatedSnakeYaml $spigotJar.FullName

    $compatDir = Join-Path $root "target\compat"
    New-Item -ItemType Directory -Force -Path $compatDir | Out-Null
    & javac -encoding UTF-8 -d $compatDir (Join-Path $root "tools\YamlCompatCheck.java")
    if ($LASTEXITCODE -ne 0) {
        throw "YamlCompatCheck 编译失败"
    }
    & java -cp "$($bungeeJar.FullName);$compatDir" YamlCompatCheck $bungeeJar.FullName
    if ($LASTEXITCODE -ne 0) {
        throw "Bungee 共享 Lib YAML 类加载检查失败"
    }
    & java -cp "$($spigotJar.FullName);$compatDir" YamlCompatCheck $spigotJar.FullName
    if ($LASTEXITCODE -ne 0) {
        throw "Spigot 共享 Lib YAML 类加载检查失败"
    }

    Write-Host "共享 Lib 插件 JAR 校验通过。"
    Write-Host "构建完成。"
} finally {
    Pop-Location
}
