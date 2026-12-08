$ErrorActionPreference = "Stop"

$relativePath = "app\src\main\java\com\example\alicehomeauto\MainActivity.kt"
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$file = Join-Path $projectRoot $relativePath

if (-not (Test-Path -LiteralPath $file)) {
    Write-Host "Не найден файл: $file" -ForegroundColor Red
    Write-Host "Положи этот скрипт в корневую папку проекта AliceHomeAuto и запусти ещё раз."
    Read-Host "Нажми Enter для выхода"
    exit 1
}

$content = Get-Content -LiteralPath $file -Raw -Encoding UTF8
$pattern = 'class\s+MainActivity\s*:\s*Activity\s*\(\s*\)\s*\{'
$matches = [regex]::Matches($content, $pattern)

if ($matches.Count -lt 2) {
    Write-Host "Найдено классов MainActivity: $($matches.Count). Ожидалось два. Файл не изменён." -ForegroundColor Yellow
    Read-Host "Нажми Enter для выхода"
    exit 1
}

# Удаляем первую реализацию класса, оставляя package и исходные импорты.
$firstClassStart = $matches[0].Index
$secondClassStart = $matches[1].Index
$prefix = $content.Substring(0, $firstClassStart)
$remaining = $content.Substring($secondClassStart)

# Добавляем импорты, необходимые оставшейся реализации.
$requiredImports = @(
    "import java.io.OutputStreamWriter",
    "import java.net.HttpURLConnection",
    "import java.net.URL",
    "import java.util.concurrent.Executors",
    "import org.json.JSONArray",
    "import org.json.JSONObject"
)

foreach ($item in $requiredImports) {
    if ($prefix -notmatch [regex]::Escape($item)) {
        $prefix = $prefix.TrimEnd() + "`r`n" + $item + "`r`n"
    }
}

$fixed = $prefix.TrimEnd() + "`r`n`r`n" + $remaining.TrimStart()

# Резервная копия рядом с исходником.
$backup = "$file.bak"
Copy-Item -LiteralPath $file -Destination $backup -Force
Set-Content -LiteralPath $file -Value $fixed -Encoding UTF8

Write-Host ""
Write-Host "Готово! Удалена старая дублирующая MainActivity." -ForegroundColor Green
Write-Host "Резервная копия: $backup"
Write-Host "Исправленный файл: $file"
Write-Host ""
Write-Host "Теперь открой Android Studio и нажми Build > Make Project."
Read-Host "Нажми Enter для закрытия"
