# 把根目录最新的网页应用（index.html + assets）同步进 Android assets。
# 改完根目录的 index.html 后，构建前先跑一次这个脚本。
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$dest = Join-Path $PSScriptRoot 'app\src\main\assets'
New-Item -ItemType Directory -Force (Join-Path $dest 'assets\avatars') | Out-Null
Copy-Item (Join-Path $root 'index.html') (Join-Path $dest 'index.html') -Force
Copy-Item (Join-Path $root 'assets\avatars\*') (Join-Path $dest 'assets\avatars\') -Recurse -Force
Write-Host 'Synced web app into android/app/src/main/assets'
