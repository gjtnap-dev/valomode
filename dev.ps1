# ValoMode 一键构建 + 部署
# 用法：  .\dev.ps1            （构建并复制到 mods）
#         .\dev.ps1 -Run       （构建、复制、并启动启动器）
param(
    [switch]$Run
)

$ErrorActionPreference = "Stop"

$proj   = "D:\mc\mods\valorant\valomode"
$mods   = "D:\mc\.minecraft\生存1.19\社长整合包1.19\.minecraft\versions\tacz val\mods"
$dist   = "D:\dsh\downloads\valomode"
$gradle = "D:\dsh\downloads\gradle-8.5\bin\gradle.bat"
$java17 = "D:\mc\.minecraft\1.20.1 + fabric\runtime\java-runtime-gamma\windows-x64\java-runtime-gamma"

$env:GRADLE_USER_HOME = "D:\dsh\cache\gradle-home"
$env:JAVA_HOME = $java17

Write-Host "[1/3] building..." -ForegroundColor Cyan
& $gradle -p $proj build --offline --no-daemon --console=plain
if ($LASTEXITCODE -ne 0) {
    Write-Host "BUILD FAILED" -ForegroundColor Red
    exit 1
}

$jar = Join-Path $proj "build\libs\valomode-0.1.0.jar"
if (-not (Test-Path $jar)) {
    Write-Host "jar not found: $jar" -ForegroundColor Red
    exit 1
}

Write-Host "[2/3] deploying..." -ForegroundColor Cyan
Copy-Item $jar (Join-Path $mods "valomode-0.1.0.jar") -Force
if (-not (Test-Path $dist)) { New-Item -ItemType Directory -Force $dist | Out-Null }
Copy-Item $jar $dist -Force
$size = [math]::Round((Get-Item $jar).Length / 1KB, 1)
Write-Host "      deployed ($size KB)" -ForegroundColor Green

Write-Host "[3/3] done." -ForegroundColor Cyan
Write-Host ""
Write-Host "只改数值: 改 config\valomode.json 后游戏内 /valo reload"
Write-Host "改 Java 代码: 需要重启游戏"

if ($Run) {
    Start-Process "D:\mc\Plain Craft Launcher 2.exe"
}
