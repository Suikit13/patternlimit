# Builds the Pattern Access Limit mod jar without Gradle.
# Usage: powershell -ExecutionPolicy Bypass -File build.ps1
$ErrorActionPreference = "Stop"

$proj = Split-Path -Parent $MyInvocation.MyCommand.Path
$libs = Join-Path $env:APPDATA "ModrinthApp\meta\libraries"
$profile = Join-Path $env:APPDATA "ModrinthApp\profiles\NeoForge 1.21.1 (1)"
$javac = "C:\Program Files\Android\Android Studio\jbr\bin\javac.exe"
$javap = "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot\bin\javap.exe"

$jars = @(
    "$libs\net\minecraft\client\1.21.1-20240808.144430\client-1.21.1-20240808.144430-srg.jar",
    "$libs\net\neoforged\neoforge\21.1.268\neoforge-21.1.268-universal.jar",
    "$libs\net\neoforged\neoforge\21.1.268\neoforge-21.1.268-client.jar",
    "$libs\net\neoforged\fancymodloader\loader\4.0.45\loader-4.0.45.jar",
    "$libs\net\neoforged\bus\8.0.5\bus-8.0.5.jar",
    "$libs\net\neoforged\mergetool\2.0.0\mergetool-2.0.0-api.jar",
    "$libs\net\fabricmc\sponge-mixin\0.16.4+mixin.0.8.7\sponge-mixin-0.16.4+mixin.0.8.7.jar",
    "$libs\it\unimi\dsi\fastutil\8.5.12\fastutil-8.5.12.jar",
    "$libs\io\netty\netty-buffer\4.1.97.Final\netty-buffer-4.1.97.Final.jar",
    "$libs\io\netty\netty-codec\4.1.97.Final\netty-codec-4.1.97.Final.jar",
    "$libs\io\netty\netty-common\4.1.97.Final\netty-common-4.1.97.Final.jar",
    "$libs\com\electronwill\night-config\core\3.8.3\core-3.8.3.jar",
    "$libs\com\electronwill\night-config\toml\3.8.3\toml-3.8.3.jar",
    "$libs\com\mojang\brigadier\1.3.10\brigadier-1.3.10.jar",
    "$libs\com\mojang\authlib\6.0.54\authlib-6.0.54.jar",
    "$libs\com\mojang\datafixerupper\8.0.16\datafixerupper-8.0.16.jar",
    (Get-ChildItem "$libs\com\google\guava\guava" -Recurse -Filter "guava-*.jar" | Where-Object { $_.Name -notmatch "sources" } | Sort-Object FullName -Descending | Select-Object -First 1).FullName,
    (Get-ChildItem "$libs\com\google\code\gson\gson" -Recurse -Filter "gson-*.jar" | Where-Object { $_.Name -notmatch "sources" } | Sort-Object FullName -Descending | Select-Object -First 1).FullName,
    (Get-ChildItem "$libs\com\google\code\findbugs\jsr305" -Recurse -Filter "jsr305-*.jar" | Select-Object -First 1).FullName,
    (Get-ChildItem "$libs\org\slf4j\slf4j-api" -Recurse -Filter "slf4j-api-*.jar" | Where-Object { $_.Name -notmatch "sources" } | Sort-Object FullName -Descending | Select-Object -First 1).FullName,
    (Get-ChildItem "$libs\org\apache\logging\log4j\log4j-api" -Recurse -Filter "log4j-api-*.jar" | Where-Object { $_.Name -notmatch "sources" } | Sort-Object FullName -Descending | Select-Object -First 1).FullName,
    "$profile\mods\appliedenergistics2-19.2.20.jar",
    (Get-ChildItem "$profile\mods" -Filter "Jade-*.jar" | Select-Object -First 1 -ExpandProperty FullName)
)
$jars = $jars | Where-Object { $_ -and (Test-Path $_) }
$cp = $jars -join ";"

$classes = Join-Path $proj "build\classes"
if (Test-Path $classes) { Remove-Item $classes -Recurse -Force }
New-Item -ItemType Directory -Force -Path $classes | Out-Null

$srcDirs = @((Join-Path $proj "src\main\java"), (Join-Path $proj "shared\src\main\java"))
$src = $srcDirs | Where-Object { Test-Path $_ } | ForEach-Object { Get-ChildItem $_ -Recurse -Filter *.java } | ForEach-Object { $_.FullName }
$javacArgs = @("-encoding", "UTF-8", "--release", "21", "-nowarn", "-cp", $cp, "-d", $classes) + $src
$prevEap = $ErrorActionPreference
$ErrorActionPreference = "Continue"
$output = & $javac @javacArgs 2>&1
$ErrorActionPreference = $prevEap
if ($LASTEXITCODE -ne 0) {
    $output | ForEach-Object { "$_" }
    throw "javac failed with exit code $LASTEXITCODE"
}
if ($output) { $output | ForEach-Object { "javac: $_" } }

# Copy resources next to classes (project-specific first, then shared)
foreach ($res in @((Join-Path $proj "src\main\resources"), (Join-Path $proj "shared\src\main\resources"))) {
    if (Test-Path $res) { Copy-Item (Join-Path $res "*") $classes -Recurse -Force }
}

# Include the project icon in the jar (referenced by logoFile in neoforge.mods.toml)
$icon = Join-Path $proj "icon.png"
if (Test-Path $icon) { Copy-Item $icon (Join-Path $classes "icon.png") -Force }

# Package jar
$jarDir = Join-Path $proj "build\libs"
New-Item -ItemType Directory -Force -Path $jarDir | Out-Null
$jarPath = Join-Path $jarDir "patternlimit-1.5.1.jar"
if (Test-Path $jarPath) { Remove-Item $jarPath -Force }

Add-Type -AssemblyName System.IO.Compression.FileSystem
Add-Type -AssemblyName System.IO.Compression
$zip = [System.IO.Compression.ZipFile]::Open($jarPath, [System.IO.Compression.ZipArchiveMode]::Create)
try {
    $base = (Resolve-Path $classes).Path.TrimEnd('\') + '\'
    Get-ChildItem $classes -Recurse -File | ForEach-Object {
        $entryName = $_.FullName.Substring($base.Length).Replace('\', '/')
        [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $_.FullName, $entryName, [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
    }
} finally {
    $zip.Dispose()
}

"Built: $jarPath ($((Get-Item $jarPath).Length) bytes)"
