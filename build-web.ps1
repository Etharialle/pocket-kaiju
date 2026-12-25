param([string]$KotlinHome = "$env:ProgramFiles\Android\Android Studio\plugins\Kotlin\kotlinc")
$ErrorActionPreference = "Stop"
$compiler = Join-Path $KotlinHome "bin/kotlinc-js.bat"
$stdlib = Join-Path $KotlinHome "lib/kotlin-stdlib-js.klib"
$output = Join-Path $PSScriptRoot "build/web"
$klib = Join-Path $PSScriptRoot "build/klib"
$sources = (Get-ChildItem -Path "$PSScriptRoot/shared/*.kt","$PSScriptRoot/web/*.kt").FullName
New-Item -ItemType Directory -Force -Path $output,$klib,"$PSScriptRoot/play" | Out-Null
& $compiler -J-Xmx1g -Xir-produce-klib-file -libraries $stdlib -ir-output-dir $klib -ir-output-name game @sources
if ($LASTEXITCODE) { throw "Kotlin/JS compilation failed." }
& $compiler -J-Xmx1g -Xir-produce-js -Xir-dce -libraries $stdlib "-Xinclude=$klib/game.klib" -ir-output-dir $output -ir-output-name game -main call
if ($LASTEXITCODE) { throw "Kotlin/JS linking failed." }
$template = Get-Content -Raw -LiteralPath "$PSScriptRoot/web/shell.html"
$js = Get-Content -Raw -LiteralPath "$output/game.js"
$html = $template.Replace("/*KOTLIN_GAME*/", $js.Replace('</script>', '<\/script>'))
[IO.File]::WriteAllText("$PSScriptRoot/play/PocketKaiju.html",$html)
Write-Output "Built play/PocketKaiju.html"
